package com.example.tutorial.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.tutorial.dto.transactions.TransactionRequest;
import com.example.tutorial.dto.transactions.TransactionResponse;
import com.example.tutorial.model.pageable.PageableTransaction;
import com.example.tutorial.service.WalletService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transferMoney(@Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(walletService.transferMoney(request, userDetails));
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@Valid@RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(walletService.deposit(userDetails, request));
    }

    @PostMapping("/withdrawal")
    public ResponseEntity<TransactionResponse> withdrawal(@Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(walletService.withdrawal(request, userDetails));
    }

    @GetMapping("/history/sender")
    public ResponseEntity<PageableTransaction> transactionHistory(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(name = "pageNo", defaultValue = "0", required = true) int pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10", required = true) int pageSize) {
        return ResponseEntity.ok(walletService.transactionHistory(userDetails, pageNo, pageSize));
    }

}
