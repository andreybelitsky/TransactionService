package com.github.andreybelitsky.transactions.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
record TreasuryRateData(
        @JsonProperty("country_currency_desc") String countryExchangeDesc,
        @JsonProperty("exchange_rate") String exchangeRate,
        @JsonProperty("record_date") String recordDate
) {
}
