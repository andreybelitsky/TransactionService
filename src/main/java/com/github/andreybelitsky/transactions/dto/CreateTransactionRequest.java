package com.github.andreybelitsky.transactions.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTransactionRequest(
        String description,
        LocalDate transactionDate,
        BigDecimal amountUsd
) {
}
