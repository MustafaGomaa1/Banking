package com.example.bank.exception.custome;

public class AmountNotEnoughException extends RuntimeException {
    public AmountNotEnoughException(String message) {
        super(message);
    }
}
