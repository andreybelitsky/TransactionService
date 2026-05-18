package com.github.andreybelitsky.transactions.controller;

import com.github.andreybelitsky.transactions.dto.ErrorResponse;
import com.github.andreybelitsky.transactions.exception.CurrencyConversionUnavailableException;
import com.github.andreybelitsky.transactions.exception.TransactionNotFoundException;
import com.github.andreybelitsky.transactions.exception.TreasuryApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TransactionNotFoundException.class)
    ResponseEntity<ErrorResponse> handleTransactionNotFound(TransactionNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of("Transaction Not Found", ex.getMessage()));
    }

    @ExceptionHandler(CurrencyConversionUnavailableException.class)
    ResponseEntity<ErrorResponse> handleCurrencyConversionUnavailable(CurrencyConversionUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ErrorResponse.of("Currency Conversion Unavailable", ex.getMessage()));
    }

    @ExceptionHandler(TreasuryApiException.class)
    ResponseEntity<ErrorResponse> handleTreasuryApiException(TreasuryApiException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ErrorResponse.of("External Service Error", ex.getMessage()));
    }
}
