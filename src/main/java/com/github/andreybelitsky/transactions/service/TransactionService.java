package com.github.andreybelitsky.transactions.service;

import com.github.andreybelitsky.transactions.domain.PurchaseTransaction;
import com.github.andreybelitsky.transactions.dto.ConvertedTransactionResponse;
import com.github.andreybelitsky.transactions.dto.CreateTransactionRequest;
import com.github.andreybelitsky.transactions.dto.TransactionResponse;
import com.github.andreybelitsky.transactions.exception.TransactionNotFoundException;
import com.github.andreybelitsky.transactions.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;
    private final ExchangeRateService exchangeRateService;

    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        PurchaseTransaction t = new PurchaseTransaction();
        t.setDescription(request.description());
        t.setTransactionDate(request.transactionDate());
        t.setAmountUsd(request.amountUsd());
        PurchaseTransaction saved = repository.save(t);
        return toResponse(saved);
    }

    public ConvertedTransactionResponse getConvertedTransaction(UUID id, String currency) {
        PurchaseTransaction t = repository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));

        ExchangeRateResult rate = exchangeRateService.getExchangeRate(currency, t.getTransactionDate());
        BigDecimal converted = t.getAmountUsd()
                .multiply(rate.exchangeRate())
                .setScale(2, RoundingMode.HALF_UP);

        return new ConvertedTransactionResponse(t.getId(), t.getDescription(),
                t.getTransactionDate(), t.getAmountUsd(), currency,
                rate.exchangeRate(), rate.rateDate(), converted);
    }

    private TransactionResponse toResponse(PurchaseTransaction t) {
        return new TransactionResponse(t.getId(), t.getDescription(), t.getTransactionDate(), t.getAmountUsd());
    }
}
