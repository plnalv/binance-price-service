package by.aliyeva.binancepriceservice.model.dto;

import java.util.List;

public record PricePageResponse(
    List<PriceDto> items,
    int page,
    int size,
    long totalElements,
    boolean hasNext
) {}
