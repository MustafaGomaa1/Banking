package com.example.bank.exception;

import java.time.Instant;

import com.example.bank.dto.ErrorObject;
import com.example.bank.exception.custome.AccountNotFoundException;
import com.example.bank.exception.custome.AmountNotEnoughException;
import com.example.bank.exception.custome.DuplicateTransactionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalException {

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorObject> accountNotFoundException(AccountNotFoundException e){
        ErrorObject error = ErrorObject.builder()
                .createAt(Instant.now())
                .message(e.getMessage())
                .statusCode(HttpStatus.NOT_FOUND.value())
                .build();
        return new ResponseEntity<>(error,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AmountNotEnoughException.class)
    public ResponseEntity<ErrorObject>amountNotEnoughException(AccountNotFoundException e ){
        ErrorObject error = ErrorObject.builder()
                .createAt(Instant.now())
                .message(e.getMessage())
                .statusCode(HttpStatus.NOT_ACCEPTABLE.value())
                .build();
        return new ResponseEntity<>(error,HttpStatus.NOT_ACCEPTABLE);
    }

    @ExceptionHandler(DuplicateTransactionException.class)
    public ResponseEntity<ErrorObject>duplicateTransactionException(DuplicateTransactionException e){
        ErrorObject error = ErrorObject.builder()
                .createAt(Instant.now())
                .message(e.getMessage())
                .statusCode(HttpStatus.NOT_ACCEPTABLE.value())
                .build();
        return new ResponseEntity<>(error,HttpStatus.NOT_ACCEPTABLE);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorObject> globalException(Exception ex) {
        ErrorObject errorObject = ErrorObject.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .createAt(Instant.now())
                .build();
        return new ResponseEntity<>(errorObject, HttpStatus.BAD_REQUEST);
    }
}
