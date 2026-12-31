package by.aliyeva.binancepriceservice.repository;

import by.aliyeva.binancepriceservice.model.entity.Price;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PriceDao {

  Price save(Price price);

  Optional<Price> getLatest(String symbol);

  Optional<BigDecimal> getAverage(String symbol, Instant from, Instant to);

  List<Price> getPricesByDateRange(String symbol, Instant from, Instant to, int limit, long offset);

  Long getCountByDateRange(String symbol, Instant from, Instant to);

  List<Price> getAllByDateRange(String symbol, Instant from, Instant to);
}
