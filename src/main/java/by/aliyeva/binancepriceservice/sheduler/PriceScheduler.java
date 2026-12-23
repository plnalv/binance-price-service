package by.aliyeva.binancepriceservice.sheduler;

import by.aliyeva.binancepriceservice.client.BinanceClient;
import by.aliyeva.binancepriceservice.model.dto.BinanceAvgPriceResponse;
import by.aliyeva.binancepriceservice.service.PriceService;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PriceScheduler {

  private final BinanceClient binanceClient;
  private final PriceService priceService;
  private final String symbol;

  public PriceScheduler(BinanceClient binanceClient,
      PriceService priceService,
      @Value("${binance.symbol}") String symbol
  ) {
    this.binanceClient = binanceClient;
    this.priceService = priceService;
    this.symbol = symbol;
  }

  @Scheduled(fixedDelayString = "${binance.poll-interval}")
  public void fetchAndSavePrice() {
    try {
      Optional<BinanceAvgPriceResponse> response = binanceClient.getAvgPrice(symbol);
      response.ifPresent(
          binanceAvgPriceResponse -> priceService.savePrice(symbol, binanceAvgPriceResponse.price()));
    } catch (Exception e) {
     log.error("Scheduler error for symbol={}", symbol);
    }
  }

}
