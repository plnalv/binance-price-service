package by.aliyeva.binancepriceservice.repository.impl;

import by.aliyeva.binancepriceservice.mapper.PriceRowMapper;
import by.aliyeva.binancepriceservice.model.entity.Price;
import by.aliyeva.binancepriceservice.repository.PriceDao;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PriceDaoImpl implements PriceDao {

  private final JdbcTemplate jdbcTemplate;
  private final PriceRowMapper priceRowMapper;

  private static final class SQL {
    static final String SAVE_PRICE = "INSERT INTO prices (symbol, price, fetched_at) VALUES (?, ?, ?)";
    static final String FIND_LATEST = "SELECT * FROM prices WHERE symbol = ? ORDER BY fetched_at DESC LIMIT 1";
    static final String FIND_AVERAGE = "SELECT AVG(price) FROM prices WHERE symbol = ? AND fetched_at BETWEEN ? AND ?";
    static final String FIND_PRICES_BY_DATE_RANGE =
        """
        SELECT *
        FROM prices 
        WHERE symbol = ? AND fetched_at BETWEEN ? AND ?
        ORDER BY fetched_at
        LIMIT ? OFFSET ?
        """;
    static final String GET_COUNT = "SELECT COUNT(*) FROM prices WHERE symbol = ? AND fetched_at BETWEEN ? AND ?";
    static final String FIND_ALL_BY_DATE_RANGE =
        """
        SELECT *
        FROM prices
        WHERE symbol = ? AND fetched_at BETWEEN ? AND ?
        ORDER BY fetched_at
        """;
  }

  @Override
  public Price save(Price price) {
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(connection -> {
      PreparedStatement ps = connection.prepareStatement(SQL.SAVE_PRICE, new String[]{"id"});
      ps.setString(1, price.getSymbol());
      ps.setBigDecimal(2, price.getPrice());
      ps.setTimestamp(3, Timestamp.from(price.getFetchedAt()));
      return ps;
    }, keyHolder);

    price.setId(Objects.requireNonNull(keyHolder.getKey()).longValue());

    return price;
  }

  @Override
  public Optional<Price> getLatest(String symbol) {
    try {
      Price price = jdbcTemplate.queryForObject(SQL.FIND_LATEST, priceRowMapper, symbol);
      return Optional.ofNullable(price);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public Optional<BigDecimal> getAverage(String symbol, Instant from, Instant to) {
    BigDecimal avgPrice = jdbcTemplate.queryForObject(SQL.FIND_AVERAGE, BigDecimal.class, symbol, Timestamp.from(from), Timestamp.from(to));
    return Optional.ofNullable(avgPrice);
  }

  @Override
  public List<Price> getPricesByDateRange(String symbol, Instant from, Instant to, int limit, long offset) {
    return jdbcTemplate.query(SQL.FIND_PRICES_BY_DATE_RANGE, priceRowMapper, symbol, Timestamp.from(from), Timestamp.from(to), limit, offset);
  }

  @Override
  public Long getCountByDateRange(String symbol, Instant from, Instant to) {
    return jdbcTemplate.queryForObject(SQL.GET_COUNT, Long.class, symbol, Timestamp.from(from), Timestamp.from(to));
  }

  @Override
  public List<Price> getAllByDateRange(String symbol, Instant from, Instant to) {
    return  jdbcTemplate.query(SQL.FIND_ALL_BY_DATE_RANGE, priceRowMapper, symbol, Timestamp.from(from), Timestamp.from(to));
  }
}
