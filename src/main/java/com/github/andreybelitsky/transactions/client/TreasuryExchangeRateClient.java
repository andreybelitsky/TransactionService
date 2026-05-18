package com.github.andreybelitsky.transactions.client;

import com.github.andreybelitsky.transactions.exception.CurrencyConversionUnavailableException;
import com.github.andreybelitsky.transactions.exception.TreasuryApiException;
import com.github.andreybelitsky.transactions.service.ExchangeRateResult;
import com.github.andreybelitsky.transactions.service.ExchangeRateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.Map;

@Slf4j
@Service
public class TreasuryExchangeRateClient implements ExchangeRateService {

    private static final String RATES_PATH = "/services/api/fiscal_service/v1/accounting/od/rates_of_exchange";
    private static final String FIELDS = "country_currency_desc,exchange_rate,record_date";

    private final RestClient restClient;
    private final String baseUrl;

    public TreasuryExchangeRateClient(
            RestClient.Builder builder,
            @Value("${treasury.api.base-url}") String baseUrl) {
        this.restClient = builder.build();
        this.baseUrl = baseUrl;
    }

    @Override
    @Cacheable(value = "exchangeRates", key = "#currency + '_' + #purchaseDate")
    public ExchangeRateResult getExchangeRate(String currency, LocalDate purchaseDate) {
        log.debug("Fetching exchange rate for currency={} purchaseDate={}", currency, purchaseDate);

        URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl + RATES_PATH)
                .queryParam("fields", FIELDS)
                .queryParam("filter", "country_currency_desc:eq:{currency},record_date:lte:{date}")
                .queryParam("sort", "-record_date")
                .queryParam("page[size]", "1")
                .buildAndExpand(Map.of("currency", currency, "date", purchaseDate))
                .toUri();

        log.debug("Calling Treasury API: {}", uri);

        TreasuryApiResponse response;
        try {
            response = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw new TreasuryApiException(
                                "Treasury API returned error status: " + res.getStatusCode());
                    })
                    .body(TreasuryApiResponse.class);

        } catch (RestClientException e) {
            log.error("Failed to call Treasury API", e);
            throw new TreasuryApiException("Failed to reach Treasury API: " + e.getMessage());
        }

        if (response == null || response.data() == null || response.data().isEmpty()) {
            throw new CurrencyConversionUnavailableException(
                    "No exchange rate available for currency '" + currency + "' on or before " + purchaseDate);
        }

        TreasuryRateData rateData = response.data().getFirst();
        LocalDate rateDate = LocalDate.parse(rateData.recordDate());
        BigDecimal exchangeRate = new BigDecimal(rateData.exchangeRate());

        LocalDate sixMonthsBeforePurchase = purchaseDate.minusMonths(6);
        if (rateDate.isBefore(sixMonthsBeforePurchase)) {
            throw new CurrencyConversionUnavailableException(
                    "No exchange rate within 6 months of purchase date for currency '" + currency + "'");
        }

        log.debug("Using exchange rate {} dated {} for currency={}", exchangeRate, rateDate, currency);
        return new ExchangeRateResult(exchangeRate, rateDate);
    }
}
