package by.aliyeva.binancepriceservice.exception.handler;

import java.time.LocalDateTime;

public record ErrorResponse(
    int status,
    String message,
    String path,
    LocalDateTime timestamp
) {

}
