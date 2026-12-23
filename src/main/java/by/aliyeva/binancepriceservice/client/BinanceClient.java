package by.aliyeva.binancepriceservice.client;

import by.aliyeva.binancepriceservice.model.dto.BinanceAvgPriceResponse;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
public class BinanceClient {

  private final RestClient restClient;

  public BinanceClient(RestClient.Builder builder, @Value("${binance.url}") String BINANCE_URL) {
    this.restClient = builder.baseUrl(BINANCE_URL).build();
  }

  public Optional<BinanceAvgPriceResponse> getAvgPrice(String symbol) {
    try {
      BinanceAvgPriceResponse binanceAvgPriceResponse = restClient.get()
          .uri(uriBuilder -> uriBuilder
              .path("/api/v3/avgPrice")
              .queryParam("symbol", symbol)
              .build())
          .retrieve()
          .onStatus(HttpStatusCode::isError, (request, response) -> {
            if (response.getStatusCode().value() == 429 || response.getStatusCode().value() == 418) {
              log.warn("Binance rate limit: status={}, retry-after={}",
                  response.getStatusCode(),
                  response.getHeaders().getFirst("Retry-After")
              );
            } else {
              log.warn("Binance API error: status={}", response.getStatusCode());
            }
          })
          .body(BinanceAvgPriceResponse.class);

      if (binanceAvgPriceResponse == null || binanceAvgPriceResponse.price() == null) {
        return Optional.empty();
      }
      return Optional.of(binanceAvgPriceResponse);
    } catch (ResourceAccessException e) {
      log.warn("Binance request failed: {}", e.getMessage());
      return Optional.empty();
    } catch (Exception e) {
      log.error("Unexpected error fetching binance avg price for symbol={}", symbol, e);
      return Optional.empty();
    }
  }
}
