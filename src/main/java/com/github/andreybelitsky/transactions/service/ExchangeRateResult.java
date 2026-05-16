package com.github.andreybelitsky.transactions.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRateResult(BigDecimal exchangeRate, LocalDate rateDate) {
}
