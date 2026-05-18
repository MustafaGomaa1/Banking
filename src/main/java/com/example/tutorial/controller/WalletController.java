package com.example.tutorial.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tutorial.dto.account.AccountRequest;
import com.example.tutorial.dto.account.AccountResponse;
import com.example.tutorial.dto.transactions.TransactionRequest;
import com.example.tutorial.dto.transactions.TransactionResponse;
import com.example.tutorial.service.WalletService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/account/new")
    public ResponseEntity<AccountResponse> createAccount(@RequestBody AccountRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return new ResponseEntity<>(walletService.createAccount(request, userDetails), HttpStatus.CREATED);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transferMony(@RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(walletService.transferMony(request, userDetails));
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(walletService.deposit(userDetails, request));
    }

    public ResponseEntity<TransactionResponse> withdrawal(@RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(walletService.withdrawal(request, userDetails));
    }
}
