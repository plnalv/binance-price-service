package by.aliyeva.binancepriceservice.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Data;

@Data
public class PriceDto {

  @NotBlank
  private String symbol;

  @NotNull
  private BigDecimal price;

  @NotNull
  private Instant fetchedAt;
}
