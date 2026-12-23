package by.aliyeva.binancepriceservice.service;

import by.aliyeva.binancepriceservice.exception.InvalidRequestException;
import by.aliyeva.binancepriceservice.exception.PriceNotFoundException;
import by.aliyeva.binancepriceservice.mapper.PriceMapper;
import by.aliyeva.binancepriceservice.model.dto.AveragePriceResponse;
import by.aliyeva.binancepriceservice.model.dto.PriceDto;
import by.aliyeva.binancepriceservice.model.dto.PricePageResponse;
import by.aliyeva.binancepriceservice.model.dto.TrendResponse;
import by.aliyeva.binancepriceservice.model.entity.Price;
import by.aliyeva.binancepriceservice.repository.PriceDao;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PriceService {

  private final PriceDao priceDao;
  private final PriceMapper priceMapper;

  public PriceService(PriceDao priceDao, PriceMapper priceMapper) {
    this.priceDao = priceDao;
    this.priceMapper = priceMapper;
  }

  public void savePrice(String symbol, BigDecimal price) {
    Price priceEntity = new Price();
    priceEntity.setSymbol(symbol);
    priceEntity.setPrice(price);
    priceEntity.setFetchedAt(Instant.now());
    priceDao.save(priceEntity);
  }

  public PriceDto getLatestPrice(String symbol) {
    return priceDao.getLatest(symbol)
        .map(priceMapper::toDto)
        .orElseThrow(() -> new PriceNotFoundException("No price found for symbol: " + symbol));
  }

  public AveragePriceResponse getAveragePrice(String symbol, Instant from, Instant to) {
    BigDecimal averagePrice = priceDao.getAverage(symbol, from, to).orElse(null);

    return new AveragePriceResponse(averagePrice);
  }

  public PricePageResponse getPricesByDateRange(String symbol, Instant from, Instant to, int page, int size) {
    if (from.isAfter(to)) {
      throw new InvalidRequestException("'from' must not be after to");
    }
    if (page < 0) {
      throw new InvalidRequestException("'page' must be >= 0");
    }
    if (size <= 0) {
      throw new InvalidRequestException("'size' must be > 0");
    }

    long offset = (long) page * size;

    List<Price> items = priceDao.getPricesByDateRange(symbol, from, to, size, offset);
    long totalElements = priceDao.getCountByDateRange(symbol, from, to);
    boolean hasNext = (long) (page + 1) * size < totalElements;

    return new PricePageResponse(
        items.stream().map(priceMapper::toDto).toList(),
        page,
        size,
        totalElements,
        hasNext
    );
  }

  //todo trend
  public TrendResponse getTrend(String symbol, Instant from, Instant to) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
