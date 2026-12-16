package com.example.tutorial.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.example.tutorial.dto.account.AccountDetails;
import com.example.tutorial.dto.account.AccountRequest;
import com.example.tutorial.dto.account.AccountResponse;
import com.example.tutorial.service.WalletService;


import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final WalletService walletService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return new ResponseEntity<>(walletService.createAccount(request, userDetails), HttpStatus.CREATED);
    }

    @GetMapping("/details")
    public ResponseEntity<AccountDetails> accountDetails(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(walletService.accountDetails(userDetails));
    }
}
