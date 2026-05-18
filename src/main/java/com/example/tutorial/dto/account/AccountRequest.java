package com.example.tutorial.dto.account;

import java.math.BigDecimal;

import com.example.tutorial.model.enums.Currency;
import com.example.tutorial.model.enums.TransactionStatus;
import com.example.tutorial.model.enums.TransactionType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class AccountRequest {
    @NotNull
    @Positive
    private BigDecimal balance;
    @NotNull
    private Currency currency;
    @NotNull
    private TransactionType type;
    @NotNull
    private TransactionStatus status;
}
