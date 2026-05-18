package com.example.tutorial.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tutorial.model.Account;
import com.example.tutorial.model.UserModel;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByUserModel(UserModel userModel);
}
