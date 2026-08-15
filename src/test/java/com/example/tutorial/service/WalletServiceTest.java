package com.example.tutorial.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.tutorial.dto.account.AccountDetails;
import com.example.tutorial.model.Account;
import com.example.tutorial.model.UserModel;
import com.example.tutorial.model.enums.Currency;
import com.example.tutorial.model.enums.Role;
import com.example.tutorial.model.enums.Status;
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

        UserDetails userDetails = User.builder()
                        .username("senderUN")
                        .password("password")
                        .authorities("ROLE_USER")
                        .build();
        UserModel senderModel = UserModel.builder()
                        .id(UUID.randomUUID())
                        .email("sender@email.com")
                        .fullName("sender")
                        .password("password")
                        .role(Role.USER)
                        .username("senderUN")
                        .build();

        UserModel receiverModel = UserModel.builder()
                        .id(UUID.randomUUID())
                        .email("receiver@email.com")
                        .fullName("receiver")
                        .password("password")
                        .role(Role.USER)
                        .username("senderUN")
                        .build();

        Account senderAccount = Account.builder()
                        .id(UUID.randomUUID())
                        .balance(BigDecimal.valueOf(1000))
                        .currency(Currency.EGP)
                        .status(Status.ACTIVE)
                        .version(1)
                        .createAt(LocalDateTime.now())
                        .userModel(senderModel)
                        .build();

        Account receiverAccount = Account.builder()
                        .id(UUID.randomUUID())
                        .balance(BigDecimal.valueOf(1000))
                        .currency(Currency.EGP)
                        .status(Status.ACTIVE)
                        .version(1)
                        .createAt(LocalDateTime.now())
                        .userModel(receiverModel)
                        .build();

        @Test
        public void Successfully_AccountDetails_ReturnAccountDetails() {
                when(userRepository.findByUsername(userDetails.getUsername())).thenReturn(Optional.of(senderModel));
                when(accountRepository.findByUserModel(senderModel)).thenReturn(Optional.of(senderAccount));

                AccountDetails details = walletService.accountDetails(userDetails);

                assertNotNull(details);
                assertEquals(senderAccount.getBalance(), details.getBalance());
                assertEquals(Currency.EGP, details.getCurrency()); // Fix type comparison
                assertEquals(senderModel.getFullName(), details.getFullName());
                assertEquals(Status.ACTIVE, details.getStatus());

                verify(userRepository).findByUsername(userDetails.getUsername());
                verify(accountRepository).findByUserModel(senderModel);
        }

        @Test
        public void ThrowException_User() {
                when(userRepository.findByUsername(userDetails.getUsername())).thenReturn(Optional.empty());

                assertThrows(UsernameNotFoundException.class, () -> walletService.accountDetails(userDetails));
                // verify(accountRepository, never()).findByUserModel(any());
        }

        @Test
        public void ThrowException_Account() {
                when(userRepository.findByUsername(userDetails.getUsername())).thenReturn(Optional.of(senderModel));
                when(accountRepository.findByUserModel(senderModel)).thenReturn(Optional.empty());
                assertThrows(UsernameNotFoundException.class, () -> walletService.accountDetails(userDetails));
                // verify(accountRepository, never()).findByUserModel(any());
        }
}
