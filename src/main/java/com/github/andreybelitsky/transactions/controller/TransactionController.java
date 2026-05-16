package com.github.andreybelitsky.transactions.controller;

import com.github.andreybelitsky.transactions.dto.ConvertedTransactionResponse;
import com.github.andreybelitsky.transactions.dto.CreateTransactionRequest;
import com.github.andreybelitsky.transactions.dto.TransactionResponse;
import com.github.andreybelitsky.transactions.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@Validated
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        return transactionService.createTransaction(request);
    }

    @GetMapping("/{id}/converted")
    public ConvertedTransactionResponse getConvertedTransaction(
            @PathVariable UUID id,
            @RequestParam @NotBlank(message = "Currency must not be blank") String currency) {
        return transactionService.getConvertedTransaction(id, currency);
    }
}
