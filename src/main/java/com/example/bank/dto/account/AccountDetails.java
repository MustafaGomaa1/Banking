package com.example.bank.dto.account;

import java.math.BigDecimal;

import com.example.bank.model.enums.Currency;
import com.example.bank.model.enums.Status;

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

public class AccountDetails {

    private String fullName;
    private BigDecimal balance;
    private Currency currency;
    private Status status;
}
