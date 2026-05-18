package com.github.andreybelitsky.transactions.client;

import com.github.andreybelitsky.transactions.exception.CurrencyConversionUnavailableException;
import com.github.andreybelitsky.transactions.exception.TreasuryApiException;
import com.github.andreybelitsky.transactions.service.ExchangeRateResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TreasuryExchangeRateClientTest {

    private MockRestServiceServer mockServer;
    private TreasuryExchangeRateClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        client = new TreasuryExchangeRateClient(builder, "https://api.fiscaldata.treasury.gov");
    }

    @Test
    void getExchangeRate_whenValidResponseReceived_returnsRate() {
        String body = """
                {
                  "data": [{
                    "country_currency_desc": "Euro Zone-Euro",
                    "exchange_rate": "1.09",
                    "record_date": "2024-03-31"
                  }]
                }
                """;

        mockServer.expect(requestTo(containsString("rates_of_exchange")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        ExchangeRateResult result = client.getExchangeRate("Euro Zone-Euro", LocalDate.of(2024, 6, 15));

        assertThat(result.exchangeRate()).isEqualByComparingTo("1.09");
        assertThat(result.rateDate()).isEqualTo(LocalDate.of(2024, 3, 31));
        mockServer.verify();
    }

    @Test
    void getExchangeRate_whenNoDataReturned_throwsCurrencyConversionUnavailable() {
        mockServer.expect(requestTo(containsString("rates_of_exchange")))
                .andRespond(withSuccess("{\"data\": []}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.getExchangeRate("Unknown-Currency", LocalDate.of(2024, 3, 15)))
                .isInstanceOf(CurrencyConversionUnavailableException.class);
        mockServer.verify();
    }

    @Test
    void getExchangeRate_whenRateIsOlderThanSixMonths_throwsCurrencyConversionUnavailable() {
        String body = """
                {
                  "data": [{
                    "country_currency_desc": "Canada-Dollar",
                    "exchange_rate": "1.35",
                    "record_date": "2023-09-30"
                  }]
                }
                """;

        mockServer.expect(requestTo(containsString("rates_of_exchange")))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 6, 15)))
                .isInstanceOf(CurrencyConversionUnavailableException.class);
        mockServer.verify();
    }

    @Test
    void getExchangeRate_acceptsRateExactlyAtSixMonthBoundary() {
        String body = """
                {
                  "data": [{
                    "country_currency_desc": "Canada-Dollar",
                    "exchange_rate": "1.35",
                    "record_date": "2023-12-15"
                  }]
                }
                """;

        mockServer.expect(requestTo(containsString("rates_of_exchange")))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        ExchangeRateResult result = client.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 6, 15));

        assertThat(result.exchangeRate()).isEqualByComparingTo("1.35");
    }

    @Test
    void getExchangeRate_throwsTreasuryApiException_whenApiReturnsServerError() {
        mockServer.expect(requestTo(containsString("rates_of_exchange")))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.getExchangeRate("Euro Zone-Euro", LocalDate.of(2024, 3, 15)))
                .isInstanceOf(TreasuryApiException.class);
        mockServer.verify();
    }
}
