package com.example.tutorial.dto.transactions;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.tutorial.model.enums.TransactionStatus;
import com.example.tutorial.model.enums.TransactionType;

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

public class TransactionResponse {
    @NotBlank
    private String senderFullname;
    @NotBlank
    private String receiverFullname;
    @NotNull
    @Positive
    private BigDecimal amount;
    @NotNull
    private Instant createAt;
    @NotNull
    private TransactionType type;
    @NotNull
    private TransactionStatus status;
}
