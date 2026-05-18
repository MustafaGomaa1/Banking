package com.example.tutorial.dto.transactions;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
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

public class TransactionRequest {
    @NotBlank(message = "Receiver Email is required")
    private String receiverEmail;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be grater than zero")
    @DecimalMin(value = "1.00", message = "Minimum transfer amount is 1 EGP")
    private BigDecimal amount;

    @NotBlank(message = "Idempotency key is required to prevent double spending")
    private String idempotencyKey;
}
