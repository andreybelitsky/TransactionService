package com.github.andreybelitsky.transactions.controller;

import com.github.andreybelitsky.transactions.dto.CreateTransactionRequest;
import com.github.andreybelitsky.transactions.exception.CurrencyConversionUnavailableException;
import com.github.andreybelitsky.transactions.exception.TreasuryApiException;
import com.github.andreybelitsky.transactions.repository.TransactionRepository;
import com.github.andreybelitsky.transactions.service.ExchangeRateResult;
import com.github.andreybelitsky.transactions.service.ExchangeRateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TransactionRepository transactionRepository;

    @MockBean
    private ExchangeRateService exchangeRateService;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
    }

    @Test
    void createTransaction_returns201_whenRequestIsValid() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest(
                "Office supplies", LocalDate.of(2024, 3, 15), new BigDecimal("49.99"));

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.description").value("Office supplies"))
                .andExpect(jsonPath("$.transactionDate").value("2024-03-15"))
                .andExpect(jsonPath("$.amountUsd").value(49.99));
    }

    @Test
    void createTransaction_returns400_whenDescriptionExceeds50Characters() throws Exception {
        String longDescription = "A".repeat(51);
        CreateTransactionRequest request = new CreateTransactionRequest(
                longDescription, LocalDate.of(2024, 3, 15), new BigDecimal("49.99"));

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_returns400_whenTransactionDateIsInTheFuture() throws Exception {
        LocalDate future = LocalDate.now().plusDays(1);
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Test\", \"transactionDate\": \"" + future
                                + "\", \"amountUsd\": 10.00}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_returns400_whenAmountIsNegative() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Test\", \"transactionDate\": \"2024-03-15\", \"amountUsd\": -1.00}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTransaction_returns400_whenAmountIsZero() throws Exception {
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Test\", \"transactionDate\": \"2024-03-15\", \"amountUsd\": 0.00}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getConvertedTransaction_returns200_withConvertedAmount() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Books\", \"transactionDate\": \"2024-03-15\", \"amountUsd\": 100.00}"))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        String id = objectMapper.readTree(responseBody).get("id").asText();

        when(exchangeRateService.getExchangeRate(eq("Canada-Dollar"), any()))
                .thenReturn(new ExchangeRateResult(new BigDecimal("1.35"), LocalDate.of(2024, 3, 31)));

        mockMvc.perform(get("/api/transactions/{id}/converted", id)
                        .param("currency", "Canada-Dollar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.amountUsd").value(100.00))
                .andExpect(jsonPath("$.exchangeRate").value(1.35))
                .andExpect(jsonPath("$.convertedAmount").value(135.00))
                .andExpect(jsonPath("$.currency").value("Canada-Dollar"))
                .andExpect(jsonPath("$.rateDate").value("2024-03-31"));
    }

    @Test
    void getConvertedTransaction_returns404_whenTransactionDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/transactions/{id}/converted", UUID.randomUUID())
                        .param("currency", "Canada-Dollar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Transaction Not Found"));
    }

    @Test
    void getConvertedTransaction_returns422_whenConversionRateUnavailable() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Books\", \"transactionDate\": \"2024-03-15\", \"amountUsd\": 50.00}"))
                .andExpect(status().isCreated())
                .andReturn();

        String id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

        when(exchangeRateService.getExchangeRate(eq("Obscure-Currency"), any()))
                .thenThrow(new CurrencyConversionUnavailableException("No rate available"));

        mockMvc.perform(get("/api/transactions/{id}/converted", id)
                        .param("currency", "Obscure-Currency"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Currency Conversion Unavailable"));
    }

    @Test
    void getConvertedTransaction_returns503_whenTreasuryApiIsUnavailable() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Books\", \"transactionDate\": \"2024-03-15\", \"amountUsd\": 50.00}"))
                .andExpect(status().isCreated())
                .andReturn();

        String id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

        when(exchangeRateService.getExchangeRate(eq("Canada-Dollar"), any()))
                .thenThrow(new TreasuryApiException("Treasury API unreachable"));

        mockMvc.perform(get("/api/transactions/{id}/converted", id)
                        .param("currency", "Canada-Dollar"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("External Service Error"));
    }

    @Test
    void storedAmountMatchesSubmittedAmount() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Exact\", \"transactionDate\": \"2024-03-15\", \"amountUsd\": 99.99}"))
                .andExpect(status().isCreated())
                .andReturn();

        String id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

        assertThat(transactionRepository.findById(UUID.fromString(id)))
                .isPresent()
                .hasValueSatisfying(t -> assertThat(t.getAmountUsd()).isEqualByComparingTo("99.99"));
    }
}
