package com.github.andreybelitsky.transactions.exception;

public class CurrencyConversionUnavailableException extends RuntimeException {

    public CurrencyConversionUnavailableException(String message) {
        super(message);
    }
}
