package com.example.tutorial.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.tutorial.repository.AccountRepository;
import com.example.tutorial.repository.TransactionRepository;
import com.example.tutorial.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WalletService walletService;

}
