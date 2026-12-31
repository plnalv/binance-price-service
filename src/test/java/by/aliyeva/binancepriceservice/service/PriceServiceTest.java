package by.aliyeva.binancepriceservice.service;

import static by.aliyeva.binancepriceservice.model.enums.Trend.UPWARD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import by.aliyeva.binancepriceservice.exception.InvalidRequestException;
import by.aliyeva.binancepriceservice.exception.PriceNotFoundException;
import by.aliyeva.binancepriceservice.mapper.PriceMapper;
import by.aliyeva.binancepriceservice.model.dto.AveragePriceResponse;
import by.aliyeva.binancepriceservice.model.dto.PriceDto;
import by.aliyeva.binancepriceservice.model.dto.PricePageResponse;
import by.aliyeva.binancepriceservice.model.dto.TrendResponse;
import by.aliyeva.binancepriceservice.model.entity.Price;
import by.aliyeva.binancepriceservice.repository.PriceDao;
import by.aliyeva.binancepriceservice.utils.TestDataLoader;
import com.fasterxml.jackson.core.type.TypeReference;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PriceServiceTest {

  private static final String SYMBOL = "BNBUSDT";
  private static final Instant FROM = Instant.parse("2026-11-26T00:00:00Z");
  private static final Instant TO = Instant.parse("2026-11-26T23:59:59Z");

  @Mock
  private PriceDao priceDao;

  @Mock
  private PriceMapper priceMapper;

  @Mock
  private TrendCalculator trendCalculator;

  @InjectMocks
  private PriceService priceService;

  private Map<String, Price> prices;
  private Map<String, PriceDto> priceDtos;
  private List<Price> allPrices;
  private List<PriceDto> allDtos;


  @BeforeEach
  void init() {
    prices = TestDataLoader.loadTestData("prices.json", new TypeReference<Map<String, Price>>() {});
    priceDtos = TestDataLoader.loadTestData("price-dtos.json", new TypeReference<Map<String, PriceDto>>() {});

    allPrices = List.of(
        prices.get("price1"),  prices.get("price2"),  prices.get("price3"),
        prices.get("price4"),  prices.get("price5"),  prices.get("price6"),
        prices.get("price7"),  prices.get("price8"),  prices.get("price9"),
        prices.get("price10"));

    allDtos = List.of(
        priceDtos.get("dto1"), priceDtos.get("dto2"), priceDtos.get("dto3"),
        priceDtos.get("dto4"), priceDtos.get("dto5"), priceDtos.get("dto6"),
        priceDtos.get("dto7"), priceDtos.get("dto8"), priceDtos.get("dto9"),
        priceDtos.get("dto10"));
  }

  @Nested
  class SavePriceTests {

    @Test
    void savePrice_WhenValidPriceDto_ThenShouldSavePrice() {
      // arrange
      BigDecimal price = new BigDecimal("551.00510312");
      Instant before = Instant.now();

      // act
      priceService.savePrice(SYMBOL, price);
      Instant after = Instant.now();

      // assert
      ArgumentCaptor<Price> captor = ArgumentCaptor.forClass(Price.class);
      verify(priceDao).save(captor.capture());
      Price saved = captor.getValue();

      assertAll(
          () -> assertThat(saved.getSymbol()).isEqualTo(SYMBOL),
          () -> assertThat(saved.getPrice()).isEqualByComparingTo(price),
          () -> assertThat(saved.getFetchedAt()).isBetween(before, after)
      );
    }
  }

  @Nested
  class GetLatestPriceTests {

    @Test
    void getLatestPrice_WhenExists_ThenReturnLatestPrice() {
      // arrange
      Price latest = allPrices.getLast();
      PriceDto latestDto = allDtos.getLast();

      when(priceDao.getLatest(SYMBOL)).thenReturn(Optional.of(latest));
      when(priceMapper.toDto(latest)).thenReturn(latestDto);

      // act
      PriceDto res = priceService.getLatestPrice(SYMBOL);

      // assert
      assertAll(
          () -> assertNotNull(res),
          () -> assertThat(res).isEqualTo(latestDto)
      );

      verify(priceDao).getLatest(SYMBOL);
      verify(priceMapper).toDto(latest);
    }

    @Test
    void getLatestPrice_WhenNotFound_ThenThrowPriceNotFoundException() {
      // arrange
      when(priceDao.getLatest(SYMBOL)).thenReturn(Optional.empty());

      // act & assert
      assertThatThrownBy(() -> priceService.getLatestPrice(SYMBOL))
          .isInstanceOf(PriceNotFoundException.class)
          .hasMessageContaining(SYMBOL);

      verify(priceMapper, never()).toDto(any());
    }
  }

  @Nested
  class GetAveragePriceTests {

    @Test
    void getAveragePrice_WhenDataExists_ThenReturnAverage() {
      // arrange
      BigDecimal avg = new BigDecimal("555.50");
      when(priceDao.getAverage(SYMBOL, FROM, TO)).thenReturn(Optional.of(avg));

      // act
      AveragePriceResponse res = priceService.getAveragePrice(SYMBOL, FROM, TO);

      // assert
      assertThat(res.averagePrice()).isEqualByComparingTo(avg);
    }

    @Test
    void getAveragePrice_WhenNoData_ThenReturnNullAverage() {
      // arrange
      when(priceDao.getAverage(SYMBOL, FROM, TO)).thenReturn(Optional.empty());

      // act
      AveragePriceResponse res = priceService.getAveragePrice(SYMBOL, FROM, TO);

      // assert
      assertThat(res.averagePrice()).isNull();
    }
  }

  @Nested
  class GetPricesByDateRangeTests {

    @ParameterizedTest
    @MethodSource("invalidRequests")
    void getPricesByDateRange_WhenInvalidRequest_ThenThenThrowInvalidRequestException(
        Instant from, Instant to,
        int page, int size
    ) {
      assertThatThrownBy(() ->
          priceService.getPricesByDateRange(SYMBOL, from, to, page, size))
          .isInstanceOf(InvalidRequestException.class);

      verify(priceDao, never()).getPricesByDateRange(any(), any(), any(), anyInt(), anyInt());
    }

    static Stream<Arguments> invalidRequests() {
      return Stream.of(
          Arguments.of(TO,   FROM, 0,  20),   // from > to
          Arguments.of(FROM, TO,  -1, 20),   // page < 0
          Arguments.of(FROM, TO,   0,  0)    // size <= 0
      );
    }

    @Test
    void getPricesByDateRange_WhenFirstPageOfTwo_ThenHasNextTrue() {
      // arrange
      Price p1 = prices.get("price1");
      Price p2 = prices.get("price2");
      PriceDto d1 = priceDtos.get("dto1");
      PriceDto d2 = priceDtos.get("dto2");

      when(priceDao.getPricesByDateRange(SYMBOL, FROM, TO, 20, 0))
          .thenReturn(List.of(p1, p2));
      when(priceDao.getCountByDateRange(SYMBOL, FROM, TO)).thenReturn(40L);
      when(priceMapper.toDto(p1)).thenReturn(d1);
      when(priceMapper.toDto(p2)).thenReturn(d2);

      // act
      PricePageResponse res =
          priceService.getPricesByDateRange(SYMBOL, FROM, TO, 0, 20);

      // assert
      assertAll(
          () -> assertThat(res.items()).containsExactly(d1, d2),
          () -> assertThat(res.page()).isZero(),
          () -> assertThat(res.size()).isEqualTo(20),
          () -> assertThat(res.totalElements()).isEqualTo(40L),
          () -> assertThat(res.hasNext()).isTrue()
      );
    }

    @Test
    void getPricesByDateRange_WhenLastFullPage_ThenHasNextFalse() {
      // arrange
      Price p1 = prices.get("price1");
      Price p2 = prices.get("price2");
      PriceDto d1 = priceDtos.get("dto1");
      PriceDto d2 = priceDtos.get("dto2");

      when(priceDao.getPricesByDateRange(SYMBOL, FROM, TO, 20, 20))
          .thenReturn(List.of(p1, p2));
      when(priceDao.getCountByDateRange(SYMBOL, FROM, TO)).thenReturn(40L);
      when(priceMapper.toDto(p1)).thenReturn(d1);
      when(priceMapper.toDto(p2)).thenReturn(d2);

      // act
      PricePageResponse res =
          priceService.getPricesByDateRange(SYMBOL, FROM, TO, 1, 20);

      // assert
      assertThat(res.hasNext()).isFalse();
    }

    @Test
    void getPricesByDateRange_WhenNoData_ThenEmptyAndNoNext() {
      // arrange
      when(priceDao.getPricesByDateRange(SYMBOL, FROM, TO, 20, 0))
          .thenReturn(List.of());
      when(priceDao.getCountByDateRange(SYMBOL, FROM, TO)).thenReturn(0L);

      // act
      PricePageResponse result =
          priceService.getPricesByDateRange(SYMBOL, FROM, TO, 0, 20);

      // assert
      assertAll(
          () -> assertThat(result.items()).isEmpty(),
          () -> assertThat(result.totalElements()).isZero(),
          () -> assertThat(result.hasNext()).isFalse()
      );
    }
  }

  @Nested
  class GetTrendTests {

    @Test
    void getTrend_WhenValid_ThenDelegatesToCalculator() {
      // arrange
      when(priceDao.getAllByDateRange(SYMBOL, FROM, TO)).thenReturn(allPrices);
      when(trendCalculator.calculate(allPrices)).thenReturn(UPWARD);

      // act
      TrendResponse result = priceService.getTrend(SYMBOL, FROM, TO);

      // assert
      assertAll(
          () -> assertThat(result.symbol()).isEqualTo(SYMBOL),
          () -> assertThat(result.startDate()).isEqualTo(FROM),
          () -> assertThat(result.endDate()).isEqualTo(TO),
          () -> assertThat(result.trend()).isEqualTo(UPWARD)
      );
      verify(trendCalculator).calculate(allPrices);
    }

    @Test
    void getTrend_WhenFromAfterTo_ThenThrowInvalidRequestException() {
      assertThatThrownBy(() -> priceService.getTrend(SYMBOL, TO, FROM))
          .isInstanceOf(InvalidRequestException.class);
      verify(trendCalculator, never()).calculate(any());
    }
  }
}
