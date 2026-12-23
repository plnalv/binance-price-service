package by.aliyeva.binancepriceservice.exception.handler;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import by.aliyeva.binancepriceservice.exception.InvalidRequestException;
import by.aliyeva.binancepriceservice.exception.PriceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(PriceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handler(PriceNotFoundException exp, HttpServletRequest request){
    return ResponseEntity
        .status(NOT_FOUND)
        .body(new ErrorResponse(
            NOT_FOUND.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now()
        ));
  }

  @ExceptionHandler(InvalidRequestException.class)
  public ResponseEntity<ErrorResponse> handler(InvalidRequestException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(BAD_REQUEST)
        .body(new ErrorResponse(
            BAD_REQUEST.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now()
        ));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handler(Exception exp, HttpServletRequest request) {
    return ResponseEntity
        .status(INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse(
            INTERNAL_SERVER_ERROR.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now()
        ));
  }
}
