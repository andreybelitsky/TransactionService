package com.github.andreybelitsky.transactions.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
record TreasuryApiResponse(List<TreasuryRateData> data) {
}
