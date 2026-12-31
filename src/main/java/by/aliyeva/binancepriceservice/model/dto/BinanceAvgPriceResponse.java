package by.aliyeva.binancepriceservice.model.dto;

import java.math.BigDecimal;

public record BinanceAvgPriceResponse(
  Integer mins,
  BigDecimal price,
  Long closeTime
) {}
