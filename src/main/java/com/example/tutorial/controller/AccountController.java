package com.example.tutorial.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tutorial.dto.account.AccountDetails;
import com.example.tutorial.dto.account.AccountRequest;
import com.example.tutorial.dto.account.AccountResponse;
import com.example.tutorial.service.WalletService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final WalletService walletService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestBody AccountRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return new ResponseEntity<>(walletService.createAccount(request, userDetails), HttpStatus.CREATED);
    }

    @GetMapping("/details")
    public ResponseEntity<AccountDetails> accountDetails(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(walletService.accountDetails(userDetails));
    }
}
