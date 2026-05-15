package com.github.andreybelitsky.transactions.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTransactionRequest(

        @NotBlank
        @Size(max = 50, message = "Description must not exceed 50 characters")
        String description,

        @NotNull
        @PastOrPresent(message = "Transaction date must not be in the future")
        LocalDate transactionDate,

        @NotNull
        @DecimalMin(value = "0.01", message = "Purchase amount must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Purchase amount must be rounded to the nearest cent")
        BigDecimal amountUsd
) {
}
