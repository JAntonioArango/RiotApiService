package com.antonio.riotapiservice.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(SummonerNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSummonerNotFoundException(SummonerNotFoundException ex) {

        logger.warn("Summoner not found: {}", ex.getMessage());

        Map<String, Object> response = Map.of(
                "error", "Summoner Not Found",
                "message", ex.getMessage(),
                "timestamp", LocalDateTime.now().toString(),
                "status", HttpStatus.NOT_FOUND.value()
                );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(RiotApiException.class)
    public ResponseEntity<Map<String, Object>> handleRiotApiException(RiotApiException ex) {

        logger.error("Riot API error: {}", ex.getMessage());

        Map<String, Object> response = Map.of(
                "error", "Riot API Error",
                "message", ex.getMessage(),
                "timestamp", LocalDateTime.now(),
                "status", HttpStatus.BAD_REQUEST.value()
                );

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {

        logger.error("Unexpected error: {}", ex.getMessage(), ex);

        Map<String, Object> response = Map.of(
                "error", "Internal Server Error",
                "message", "An unexpected error occurred",
                "timestamp", LocalDateTime.now(),
                "status", HttpStatus.INTERNAL_SERVER_ERROR.value()
                );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

}
