package com.github.andreybelitsky.transactions.service;

import com.github.andreybelitsky.transactions.domain.PurchaseTransaction;
import com.github.andreybelitsky.transactions.dto.ConvertedTransactionResponse;
import com.github.andreybelitsky.transactions.dto.CreateTransactionRequest;
import com.github.andreybelitsky.transactions.dto.TransactionResponse;
import com.github.andreybelitsky.transactions.exception.TransactionNotFoundException;
import com.github.andreybelitsky.transactions.exception.TreasuryApiException;
import com.github.andreybelitsky.transactions.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @Mock
    private ExchangeRateService exchangeRateService;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void createTransaction_savesAndReturnsTransaction() {
        CreateTransactionRequest request = new CreateTransactionRequest(
                "Groceries", LocalDate.of(2024, 3, 15), new BigDecimal("49.99"));

        PurchaseTransaction saved = buildTransaction(UUID.randomUUID(), "Groceries",
                LocalDate.of(2024, 3, 15), new BigDecimal("49.99"));
        when(repository.save(any())).thenReturn(saved);

        TransactionResponse response = transactionService.createTransaction(request);

        assertThat(response.id()).isEqualTo(saved.getId());
        assertThat(response.description()).isEqualTo("Groceries");
        assertThat(response.transactionDate()).isEqualTo(LocalDate.of(2024, 3, 15));
        assertThat(response.amountUsd()).isEqualByComparingTo("49.99");

        ArgumentCaptor<PurchaseTransaction> captor = ArgumentCaptor.forClass(PurchaseTransaction.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getDescription()).isEqualTo("Groceries");
        assertThat(captor.getValue().getAmountUsd()).isEqualByComparingTo("49.99");
    }

    @Test
    void getConvertedTransaction_returnsConvertedAmountUsingExchangeRate() {
        UUID id = UUID.randomUUID();
        PurchaseTransaction transaction = buildTransaction(id, "Cleaning supplies",
                LocalDate.of(2024, 3, 15), new BigDecimal("100.00"));

        when(repository.findById(id)).thenReturn(Optional.of(transaction));
        when(exchangeRateService.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 3, 15)))
                .thenReturn(new ExchangeRateResult(new BigDecimal("1.35"), LocalDate.of(2024, 3, 31)));

        ConvertedTransactionResponse response =
                transactionService.getConvertedTransaction(id, "Canada-Dollar");

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.amountUsd()).isEqualByComparingTo("100.00");
        assertThat(response.exchangeRate()).isEqualByComparingTo("1.35");
        assertThat(response.convertedAmount()).isEqualByComparingTo("135.00");
        assertThat(response.currency()).isEqualTo("Canada-Dollar");
        assertThat(response.rateDate()).isEqualTo(LocalDate.of(2024, 3, 31));
    }

    @Test
    void getConvertedTransaction_roundsConvertedAmountToTwoDecimalPlaces() {
        UUID id = UUID.randomUUID();
        PurchaseTransaction transaction = buildTransaction(id, "Groceries",
                LocalDate.of(2024, 3, 15), new BigDecimal("10.00"));

        when(repository.findById(id)).thenReturn(Optional.of(transaction));
        when(exchangeRateService.getExchangeRate("Euro Zone-Euro", LocalDate.of(2024, 3, 15)))
                .thenReturn(new ExchangeRateResult(new BigDecimal("1.2345"), LocalDate.of(2024, 3, 31)));

        ConvertedTransactionResponse response =
                transactionService.getConvertedTransaction(id, "Euro Zone-Euro");

        assertThat(response.convertedAmount()).isEqualByComparingTo("12.35");
    }

    @Test
    void getConvertedTransaction_propagatesTreasuryApiException() {
        UUID id = UUID.randomUUID();
        PurchaseTransaction transaction = buildTransaction(id, "Cleaning supplies",
                LocalDate.of(2024, 3, 15), new BigDecimal("100.00"));

        when(repository.findById(id)).thenReturn(Optional.of(transaction));
        when(exchangeRateService.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 3, 15)))
                .thenThrow(new TreasuryApiException("Treasury API unreachable"));

        assertThatThrownBy(() -> transactionService.getConvertedTransaction(id, "Canada-Dollar"))
                .isInstanceOf(TreasuryApiException.class)
                .hasMessageContaining("Treasury API unreachable");
    }

    @Test
    void getConvertedTransaction_whenTransactionDoesNotExist_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getConvertedTransaction(id, "Euro Zone-Euro"))
                .isInstanceOf(TransactionNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    private PurchaseTransaction buildTransaction(UUID id, String description,
                                                  LocalDate date, BigDecimal amount) {
        PurchaseTransaction t = new PurchaseTransaction();
        t.setId(id);
        t.setDescription(description);
        t.setTransactionDate(date);
        t.setAmountUsd(amount);
        return t;
    }
}
