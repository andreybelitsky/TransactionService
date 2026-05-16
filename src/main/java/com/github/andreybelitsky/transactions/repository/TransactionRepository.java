package com.github.andreybelitsky.transactions.repository;

import com.github.andreybelitsky.transactions.domain.PurchaseTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransactionRepository extends JpaRepository<PurchaseTransaction, UUID> {
}
