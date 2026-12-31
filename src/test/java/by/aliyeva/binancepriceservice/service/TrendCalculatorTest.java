package by.aliyeva.binancepriceservice.service;

import static by.aliyeva.binancepriceservice.model.enums.Trend.DOWNWARD;
import static by.aliyeva.binancepriceservice.model.enums.Trend.FLAT;
import static by.aliyeva.binancepriceservice.model.enums.Trend.UPWARD;
import static org.assertj.core.api.Assertions.assertThat;

import by.aliyeva.binancepriceservice.model.entity.Price;
import by.aliyeva.binancepriceservice.utils.TestDataLoader;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TrendCalculatorTest {

  private final TrendCalculator calculator = new TrendCalculator();
  private Map<String, List<Price>> data;

  @BeforeEach
  void init() {
    data = TestDataLoader.loadTestData("trend-prices.json", new TypeReference<Map<String, List<Price>>>() {});
  }

  @Nested
  class Upward {

    @Test
    void calculate_whenPricesGrowMonotonically_thenUpward() {
      assertThat(calculator.calculate(data.get("upward"))).isEqualTo(UPWARD);
    }
  }

  @Nested
  class Downward {

    @Test
    void calculate_whenPricesFallMonotonically_thenDownward() {
      assertThat(calculator.calculate(data.get("downward"))).isEqualTo(DOWNWARD);
    }
  }

  @Nested
  class Flat {

    @Test
    void calculate_whenPricesOscillateWithinThreshold_thenFlat() {
      assertThat(calculator.calculate(data.get("flat"))).isEqualTo(FLAT);
    }

    @Test
    void calculate_whenFewerThanFourRecords_thenFlat() {
      assertThat(calculator.calculate(data.get("tooFew"))).isEqualTo(FLAT);
    }

    @Test
    void calculate_whenAllTimestampsAreEqual_thenFlat() {
      assertThat(calculator.calculate(data.get("sameTime"))).isEqualTo(FLAT);
    }
  }

  @Test
  void calculate_whenListIsEmpty_thenFlat() {
    assertThat(calculator.calculate(List.of())).isEqualTo(FLAT);
  }
}
