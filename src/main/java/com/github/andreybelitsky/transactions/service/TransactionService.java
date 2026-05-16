package com.github.andreybelitsky.transactions.service;

import com.github.andreybelitsky.transactions.dto.ConvertedTransactionResponse;
import com.github.andreybelitsky.transactions.dto.CreateTransactionRequest;
import com.github.andreybelitsky.transactions.dto.TransactionResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TransactionService {

    // TODO: inject TransactionRepository
    // TODO: inject ExchangeRateService

    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        // TODO: persist and return
        return null;
    }

    public ConvertedTransactionResponse getConvertedTransaction(UUID id, String currency) {
        // TODO: fetch, convert and return
        return null;
    }
}
