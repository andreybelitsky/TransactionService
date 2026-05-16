package com.github.andreybelitsky.transactions.service;

import java.time.LocalDate;

public interface ExchangeRateService {

    ExchangeRateResult getExchangeRate(String currency, LocalDate purchaseDate);
}
