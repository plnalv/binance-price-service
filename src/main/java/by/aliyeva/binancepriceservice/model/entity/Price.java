package by.aliyeva.binancepriceservice.model.entity;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Price {

  private Long id;

  private String symbol;

  private BigDecimal price;

  private Instant fetchedAt;

}

