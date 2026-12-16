package com.example.tutorial.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.tutorial.dto.account.AccountRequest;
import com.example.tutorial.dto.transactions.TransactionRequest;
import com.example.tutorial.exception.custome.AccountNotFoundException;
import com.example.tutorial.exception.custome.AmountNotEnoughException;
import com.example.tutorial.exception.custome.DuplicateTransactionException;
import com.example.tutorial.model.Account;
import com.example.tutorial.model.Transaction;
import com.example.tutorial.model.UserModel;
import com.example.tutorial.model.enums.Status;
import com.example.tutorial.model.enums.TransactionStatus;
import com.example.tutorial.model.enums.TransactionType;
import com.example.tutorial.repository.AccountRepository;
import com.example.tutorial.repository.TransactionRepository;
import com.example.tutorial.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

        @Mock AccountRepository accountRepository;
        @Mock TransactionRepository transactionRepository;
        @Mock UserRepository userRepository;
        @InjectMocks WalletService walletService;

        @Mock UserDetails userDetails;
        @Mock UserModel user;
        @Mock UserModel receiver;
        @Mock TransactionRequest request;

        Account account;
        Account receiverAccount;

        @BeforeEach
        void setUp() {
                account = Account.builder().userModel(user).balance(money("500")).status(Status.ACTIVE).build();
                receiverAccount = Account.builder().userModel(receiver).balance(money("100")).status(Status.ACTIVE).build();
        }

        private static BigDecimal money(String value) {
                return new BigDecimal(value);
        }

        private void givenUser() {
                when(userDetails.getUsername()).thenReturn("mustafa");
                when(userRepository.findByUsername("mustafa")).thenReturn(Optional.of(user));
        }

        private void givenUserWithAccount() {
                givenUser();
                when(accountRepository.findByUserModel(user)).thenReturn(Optional.of(account));
        }

        private void givenReceiverWithAccount() {
                when(request.getReceiverEmail()).thenReturn("receiver@test.com");
                when(userRepository.findByEmail("receiver@test.com")).thenReturn(Optional.of(receiver));
                when(accountRepository.findByUserModel(receiver)).thenReturn(Optional.of(receiverAccount));
        }

        private void givenDuplicateKey() {
                when(transactionRepository.findByIdempotencyKey(any()))
                        .thenReturn(Optional.of(mock(Transaction.class)));
        }

        private Transaction savedTransaction() {
                ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
                verify(transactionRepository).save(captor.capture());
                return captor.getValue();
        }

        @Nested
        class AccountTests {

                @Test
                void accountDetails_returnsDetails() {
                        givenUserWithAccount();
                        when(user.getFullName()).thenReturn("Mustafa Gomaa");

                        var result = walletService.accountDetails(userDetails);

                        assertEquals("Mustafa Gomaa", result.getFullName());
                        assertEquals(money("500"), result.getBalance());
                        assertEquals(Status.ACTIVE, result.getStatus());
                }

                @Test
                void accountDetails_noAccount_throws() {
                        givenUser();
                        when(accountRepository.findByUserModel(user)).thenReturn(Optional.empty());

                        assertThrows(AccountNotFoundException.class,
                                () -> walletService.accountDetails(userDetails));
                }

                @Test
                void createAccount_savesActiveAccount() {
                        givenUser();
                        when(user.getFullName()).thenReturn("Mustafa Gomaa");
                        AccountRequest accountRequest = mock(AccountRequest.class);
                        when(accountRequest.getBalance()).thenReturn(money("250"));

                        var result = walletService.createAccount(accountRequest, userDetails);

                        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
                        verify(accountRepository).save(captor.capture());
                        assertEquals(money("250"), captor.getValue().getBalance());
                        assertEquals(Status.ACTIVE, captor.getValue().getStatus());
                        assertTrue(result.getMessage().contains("Mustafa Gomaa"));
                }

                @Test
                void createAccount_unknownUser_throws() {
                        when(userDetails.getUsername()).thenReturn("ghost");
                        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

                        assertThrows(UsernameNotFoundException.class,
                                () -> walletService.createAccount(mock(AccountRequest.class), userDetails));
                        verify(accountRepository, never()).save(any());
                }
        }

        @Nested
        class TransferTests {

                @Test
                void movesMoneyAndSavesTransaction() {
                        givenUserWithAccount();
                        givenReceiverWithAccount();
                        when(request.getAmount()).thenReturn(money("200"));

                        var result = walletService.transferMoney(request, userDetails);

                        assertEquals(money("300"), account.getBalance());
                        assertEquals(money("300"), receiverAccount.getBalance());
                        Transaction tx = savedTransaction();
                        assertSame(account, tx.getSender());
                        assertSame(receiverAccount, tx.getReceiver());
                        assertEquals(TransactionType.TRANSFER, tx.getType());
                        assertEquals(TransactionStatus.SUCCESS, result.getStatus());
                }

                @Test
                void exactBalance_isAllowed() {
                        givenUserWithAccount();
                        givenReceiverWithAccount();
                        when(request.getAmount()).thenReturn(money("500"));

                        walletService.transferMoney(request, userDetails);

                        assertEquals(money("0"), account.getBalance());
                }

                @Test
                void insufficientBalance_throwsAndSavesNothing() {
                        givenUserWithAccount();
                        givenReceiverWithAccount();
                        when(request.getAmount()).thenReturn(money("501"));

                        assertThrows(IllegalStateException.class,
                                () -> walletService.transferMoney(request, userDetails));
                        assertEquals(money("500"), account.getBalance());
                        verify(accountRepository, never()).save(any());
                        verify(transactionRepository, never()).save(any());
                }

                @Test
                void unknownReceiver_throws() {
                        when(request.getReceiverEmail()).thenReturn("nobody@test.com");
                        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());

                        assertThrows(UsernameNotFoundException.class,
                                () -> walletService.transferMoney(request, userDetails));
                        verify(transactionRepository, never()).save(any());
                }

                @Test
                void duplicateKey_throwsBeforeAnyWork() {
                        givenDuplicateKey();

                        assertThrows(DuplicateTransactionException.class,
                                () -> walletService.transferMoney(request, userDetails));
                        verifyNoInteractions(userRepository, accountRepository);
                }
        }

        @Nested
        class DepositTests {

                @Test
                void addsMoneyAndSavesTransaction() {
                        givenUserWithAccount();
                        when(request.getAmount()).thenReturn(money("50"));

                        var result = walletService.deposit(userDetails, request);

                        assertEquals(money("550"), account.getBalance());
                        assertEquals(money("550"), result.getAmount()); // returns the new balance
                        assertEquals(TransactionType.DEPOSIT, savedTransaction().getType());
                }

                @Test
                void duplicateKey_throws() {
                        givenDuplicateKey();

                        assertThrows(DuplicateTransactionException.class,
                                () -> walletService.deposit(userDetails, request));
                        verifyNoInteractions(userRepository, accountRepository);
                }
        }

        @Nested
        class WithdrawalTests {

                @Test
                void subtractsMoney() {
                        givenUserWithAccount();
                        when(request.getAmount()).thenReturn(money("50"));

                        var result = walletService.withdrawal(request, userDetails);

                        assertEquals(money("450"), account.getBalance());
                        assertEquals(money("450"), result.getAmount());
                }

                @Test
                void isNotRecordedAsDeposit() { // fails with the current code
                        givenUserWithAccount();
                        when(request.getAmount()).thenReturn(money("50"));

                        walletService.withdrawal(request, userDetails);

                        assertNotEquals(TransactionType.DEPOSIT, savedTransaction().getType());
                }

                @Test
                void insufficientBalance_throws() {
                        givenUserWithAccount();
                        when(request.getAmount()).thenReturn(money("900"));

                        assertThrows(AmountNotEnoughException.class,
                                () -> walletService.withdrawal(request, userDetails));
                        verify(transactionRepository, never()).save(any());
                }

                @Test
                void duplicateKey_throws() {
                        givenDuplicateKey();

                        assertThrows(DuplicateTransactionException.class,
                                () -> walletService.withdrawal(request, userDetails));
                        verifyNoInteractions(userRepository, accountRepository);
                }
        }

        @Nested
        class HistoryTests {

                @Test
                void mapsTransfers() {
                        givenUserWithAccount();
                        when(user.getFullName()).thenReturn("Sender Name");
                        when(receiver.getFullName()).thenReturn("Receiver Name");
                        Transaction tx = Transaction.builder()
                                .sender(account).receiver(receiverAccount).amount(money("10"))
                                .type(TransactionType.TRANSFER).status(TransactionStatus.SUCCESS).build();
                        PageRequest pageable = PageRequest.of(0, 5);
                        when(transactionRepository.findBySender(account, pageable))
                                .thenReturn(new PageImpl<>(List.of(tx), pageable, 1));

                        var result = walletService.transactionHistory(userDetails, 0, 5);

                        assertEquals(1, result.getTotalElements());
                        assertEquals("Sender Name", result.getTransactions().get(0).getSenderFullname());
                        assertEquals("Receiver Name", result.getTransactions().get(0).getReceiverFullname());
                }

                @Test
                void handlesWithdrawalWithoutReceiver() { // fails with the current code (NPE)
                        givenUserWithAccount();
                        when(user.getFullName()).thenReturn("Sender Name");
                        Transaction tx = Transaction.builder()
                                .sender(account).receiver(null).amount(money("10"))
                                .status(TransactionStatus.SUCCESS).build();
                        PageRequest pageable = PageRequest.of(0, 5);
                        when(transactionRepository.findBySender(account, pageable))
                                .thenReturn(new PageImpl<>(List.of(tx), pageable, 1));

                        assertDoesNotThrow(() -> walletService.transactionHistory(userDetails, 0, 5));
                }
        }
}