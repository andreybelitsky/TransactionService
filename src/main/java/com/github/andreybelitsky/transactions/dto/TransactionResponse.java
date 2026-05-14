package com.github.andreybelitsky.transactions.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String description,
        LocalDate transactionDate,
        BigDecimal amountUsd) {
}
