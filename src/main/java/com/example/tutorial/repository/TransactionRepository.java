package com.example.tutorial.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tutorial.model.Account;
import com.example.tutorial.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {



    Page<Transaction> findBySender(Account sender, Pageable pageable);

    Page<Transaction> findByReceiver(Account receiver, Pageable pageable);

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
}
