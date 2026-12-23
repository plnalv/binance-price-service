package by.aliyeva.binancepriceservice.controller;

import by.aliyeva.binancepriceservice.model.dto.AveragePriceResponse;
import by.aliyeva.binancepriceservice.model.dto.PriceDto;
import by.aliyeva.binancepriceservice.model.dto.PricePageResponse;
import by.aliyeva.binancepriceservice.model.dto.TrendResponse;
import by.aliyeva.binancepriceservice.service.PriceService;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/prices")
public class PriceController {

  private final PriceService priceService;
  private final String symbol;

  public PriceController(PriceService priceService, @Value("${binance.symbol}") String symbol) {
    this.priceService = priceService;
    this.symbol = symbol;
  }

  @GetMapping("/latest")
  public ResponseEntity<PriceDto> getLatest() {
    return ResponseEntity.ok(priceService.getLatestPrice(symbol));
  }

  @GetMapping("/average")
  public ResponseEntity<AveragePriceResponse> getAverage(@RequestParam Instant from, @RequestParam Instant to) {
    return ResponseEntity.ok(priceService.getAveragePrice(symbol, from, to));
  }

  @GetMapping
  public ResponseEntity<PricePageResponse> getPrices(
      @RequestParam Instant from, @RequestParam Instant to, @RequestParam int page, @RequestParam int size
  ) {
    return ResponseEntity.ok(priceService.getPricesByDateRange(symbol, from, to, page, size));
  }

  @GetMapping("/trend")
  public ResponseEntity<TrendResponse> getTrend(@RequestParam Instant from, @RequestParam Instant to) {
    return ResponseEntity.ok(priceService.getTrend(symbol, from, to));
  }
}
