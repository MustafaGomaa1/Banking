package com.example.bank.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bank.model.Account;
import com.example.bank.model.UserModel;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByUserModel(UserModel userModel);
}
