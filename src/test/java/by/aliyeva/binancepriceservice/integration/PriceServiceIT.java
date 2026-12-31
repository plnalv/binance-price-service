package by.aliyeva.binancepriceservice.integration;

import static by.aliyeva.binancepriceservice.model.enums.Trend.FLAT;
import static by.aliyeva.binancepriceservice.model.enums.Trend.UPWARD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import by.aliyeva.binancepriceservice.exception.InvalidRequestException;
import by.aliyeva.binancepriceservice.exception.PriceNotFoundException;
import by.aliyeva.binancepriceservice.integration.config.AbstractIT;
import by.aliyeva.binancepriceservice.model.dto.AveragePriceResponse;
import by.aliyeva.binancepriceservice.model.dto.PriceDto;
import by.aliyeva.binancepriceservice.model.dto.PricePageResponse;
import by.aliyeva.binancepriceservice.model.dto.TrendResponse;
import by.aliyeva.binancepriceservice.model.entity.Price;
import by.aliyeva.binancepriceservice.repository.PriceDao;
import by.aliyeva.binancepriceservice.service.PriceService;
import by.aliyeva.binancepriceservice.utils.TestDataLoader;
import com.fasterxml.jackson.core.type.TypeReference;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PriceServiceIT extends AbstractIT {

  @Value("${binance.symbol}")
  private String SYMBOL;
  private static final Instant FROM = Instant.parse("2026-11-26T00:00:00Z");
  private static final Instant TO   = Instant.parse("2026-11-26T00:05:00Z");

  @Autowired
  private PriceService priceService;

  @Autowired
  private PriceDao priceDao;

  @BeforeEach
  void init() {
    Map<String, Price> map = TestDataLoader.loadTestData("prices.json", new TypeReference<Map<String, Price>>() {});
    List<Price> allPrices = List.of(
        map.get("price1"), map.get("price2"), map.get("price3"), map.get("price4"), map.get("price5"),
        map.get("price6"), map.get("price7"), map.get("price8"), map.get("price9"), map.get("price10"));

    for (Price p : allPrices) {
      priceDao.save(p);
    }
  }

  @Nested
  class SavePrice {

    @Test
    void savePrice_WhenValidPriceDto_ThenSave() {
      // arrange
      BigDecimal price = new BigDecimal("600.12345678");

      // act
      priceService.savePrice(SYMBOL, price);
      PriceDto latest = priceService.getLatestPrice(SYMBOL);

      // assert
      assertAll(
          () -> assertThat(latest.getPrice()).isEqualByComparingTo(price),
          () -> assertThat(latest.getFetchedAt()).isNotNull()
      );
    }
  }

  @Nested
  class GetLatestPriceTests {

    @Test
    void getLatestPrice_WhenFetchingFromRealDb_ThenReturnLastByFetchedAt() {
      // act
      PriceDto result = priceService.getLatestPrice(SYMBOL);

      // assert
      assertAll(
          () -> assertThat(result.getSymbol()).isEqualTo(SYMBOL),
          () -> assertThat(result.getPrice()).isEqualByComparingTo("553.50"),
          () -> assertThat(result.getFetchedAt()).isEqualTo(Instant.parse("2026-11-26T00:04:30Z"))
      );
    }

    @Test
    void getLatestPrice_WhenNoData_ThenThrowPriceNotFoundException() {
      assertThatThrownBy(() -> priceService.getLatestPrice("NONEXISTENT"))
          .isInstanceOf(PriceNotFoundException.class)
          .hasMessageContaining("NONEXISTENT");
    }
  }

  @Nested
  class GetAveragePriceTests {

    @Test
    void getAveragePrice_WhenFetchingFromRealDb_ThenReturnAverage() {
      // act
      AveragePriceResponse result = priceService.getAveragePrice(SYMBOL, FROM, TO);

      // assert
      assertThat(result.averagePrice()).isEqualByComparingTo("551.705");
    }

    @Test
    void getAveragePrice_WhenNoData_ThenReturnNull() {
      // arrange
      Instant emptyFrom = Instant.parse("2025-01-01T00:00:00Z");
      Instant emptyTo   = Instant.parse("2025-01-02T00:00:00Z");

      // act & assert
      AveragePriceResponse result = priceService.getAveragePrice(SYMBOL, emptyFrom, emptyTo);

      assertThat(result.averagePrice()).isNull();
    }
  }

  @Nested
  class GetPricesByDateRangeTests {

    @Test
    void getPricesByDateRange_WhenFirstPage_ThenHasNextTrue() {
      // act
      PricePageResponse result =
          priceService.getPricesByDateRange(SYMBOL, FROM, TO, 0, 5);

      // assert
      assertAll(
          () -> assertThat(result.items()).hasSize(5),
          () -> assertThat(result.items().getFirst().getFetchedAt())
              .isEqualTo(Instant.parse("2026-11-26T00:00:00Z")),
          () -> assertThat(result.items().getLast().getFetchedAt())
              .isEqualTo(Instant.parse("2026-11-26T00:02:00Z")),
          () -> assertThat(result.totalElements()).isEqualTo(10L),
          () -> assertThat(result.hasNext()).isTrue()
      );
    }

    @Test
    void getPricesByDateRange_WhenLastPage_ThenHasNextFalse() {
      // act
      PricePageResponse result = priceService.getPricesByDateRange(SYMBOL, FROM, TO, 1, 5);

      // assert
      assertAll(
          () -> assertThat(result.items()).hasSize(5),
          () -> assertThat(result.items().getLast().getFetchedAt())
              .isEqualTo(Instant.parse("2026-11-26T00:04:30Z")),
          () -> assertThat(result.hasNext()).isFalse()
      );
    }

    @Test
    void getPricesByDateRange_WhenSizeBiggerThanTotal_ThenHasNextFalse() {
      // act
      PricePageResponse result = priceService.getPricesByDateRange(SYMBOL, FROM, TO, 0, 20);

      // assert
      assertAll(
          () -> assertThat(result.items()).hasSize(10),
          () -> assertThat(result.hasNext()).isFalse()
      );
    }

    @Test
    void getPricesByDateRange_WhenPageBeyondData_ThenReturnEmptyList() {
      // act
      PricePageResponse result = priceService.getPricesByDateRange(SYMBOL, FROM, TO, 5, 5);

      // assert
      assertAll(
          () -> assertThat(result.items()).isEmpty(),
          () -> assertThat(result.totalElements()).isEqualTo(10L),
          () -> assertThat(result.hasNext()).isFalse()
      );
    }
  }

  @Nested
  class GetTrendTests {

    @Test
    void getTrend_WhenPricesGrow_ThenUpward() {
      TrendResponse result = priceService.getTrend(SYMBOL, FROM, TO);
      assertThat(result.trend()).isEqualTo(UPWARD);
    }

    @Test
    void getTrend_WhenFromAfterTo_ThenThrowInvalidRequestException() {
      assertThatThrownBy(() -> priceService.getTrend(SYMBOL, TO, FROM))
          .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void getTrend_WhenNoData_ThenFlat() {
      // arrange
      Instant emptyFrom = Instant.parse("2025-01-01T00:00:00Z");
      Instant emptyTo   = Instant.parse("2025-01-02T00:00:00Z");

      // act & assert
      TrendResponse result = priceService.getTrend(SYMBOL, emptyFrom, emptyTo);
      assertThat(result.trend()).isEqualTo(FLAT);
    }
  }
}
