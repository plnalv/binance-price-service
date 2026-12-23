package by.aliyeva.binancepriceservice.mapper;

import by.aliyeva.binancepriceservice.model.entity.Price;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class PriceRowMapper implements RowMapper<Price> {

  @Override
  public Price mapRow(ResultSet rs, int rowNum) throws SQLException {
    Price price = new Price();
    price.setId(rs.getLong("id"));
    price.setSymbol(rs.getString("symbol"));
    price.setPrice(rs.getBigDecimal("price"));
    price.setFetchedAt(rs.getTimestamp("fetched_at").toInstant());
    return price;
  }
}
