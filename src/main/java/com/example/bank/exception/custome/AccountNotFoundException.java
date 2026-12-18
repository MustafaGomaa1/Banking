package com.example.bank.exception.custome;

public class AccountNotFoundException extends RuntimeException{

    public AccountNotFoundException(String msg){
        super(msg);
    }

    public AccountNotFoundException(){
        super();
    }
}
