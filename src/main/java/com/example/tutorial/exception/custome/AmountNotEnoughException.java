package com.example.tutorial.exception.custome;

public class AmountNotEnoughException extends RuntimeException {
    public AmountNotEnoughException(String message) {
        super(message);
    }
}
