package by.aliyeva.binancepriceservice.service;

import static by.aliyeva.binancepriceservice.model.enums.Trend.DOWNWARD;
import static by.aliyeva.binancepriceservice.model.enums.Trend.FLAT;
import static by.aliyeva.binancepriceservice.model.enums.Trend.UPWARD;

import by.aliyeva.binancepriceservice.model.entity.Price;
import by.aliyeva.binancepriceservice.model.enums.Trend;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TrendCalculator {

  private static final int MIN_RECORDS_FOR_TREND = 4;
  private static final BigDecimal TREND_THRESHOLD = new BigDecimal("0.005");
  private static final int CALC_SCALE = 10;

  public Trend calculate(List<Price> prices) {
    int n = prices.size();

    if (n < MIN_RECORDS_FOR_TREND) {
      return FLAT;
    }

    BigDecimal sumX = BigDecimal.ZERO;
    BigDecimal sumY = BigDecimal.ZERO;

    for (Price price : prices) {
      sumX = sumX.add(BigDecimal.valueOf(price.getFetchedAt().toEpochMilli()));
      sumY = sumY.add(price.getPrice());
    }

    BigDecimal meanX = sumX.divide(BigDecimal.valueOf(n), CALC_SCALE, RoundingMode.HALF_UP);
    BigDecimal meanY = sumY.divide(BigDecimal.valueOf(n), CALC_SCALE, RoundingMode.HALF_UP);

    BigDecimal numerator = BigDecimal.ZERO;
    BigDecimal denominator = BigDecimal.ZERO;

    for (Price price : prices) {
      BigDecimal x = BigDecimal.valueOf(price.getFetchedAt().toEpochMilli());
      BigDecimal y = price.getPrice();
      BigDecimal dx = x.subtract(meanX);
      BigDecimal dy = y.subtract(meanY);

      numerator = numerator.add(dx.multiply(dy));
      denominator = denominator.add(dx.multiply(dx));
    }

    if (denominator.signum() == 0 || meanY.signum() == 0) {
      return FLAT;
    }

    BigDecimal b = numerator.divide(denominator, CALC_SCALE, RoundingMode.HALF_UP);

    long duration = prices.getLast().getFetchedAt().toEpochMilli() - prices.getFirst().getFetchedAt().toEpochMilli();

    if (duration == 0) {
      return FLAT;
    }

    BigDecimal totalChange = b.multiply(BigDecimal.valueOf(duration));
    BigDecimal relativeChange = totalChange.divide(meanY, CALC_SCALE, RoundingMode.HALF_UP);

    if (relativeChange.compareTo(TREND_THRESHOLD) > 0) {
      return UPWARD;
    } else if (relativeChange.compareTo(TREND_THRESHOLD.negate()) < 0) {
      return DOWNWARD;
    } else {
      return FLAT;
    }
  }
}
