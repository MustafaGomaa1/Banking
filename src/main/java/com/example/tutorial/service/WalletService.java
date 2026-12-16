package com.example.tutorial.service;

import java.time.Instant;
import java.time.LocalDateTime;

import com.example.tutorial.exception.custome.AccountNotFoundException;
import com.example.tutorial.exception.custome.AmountNotEnoughException;
import com.example.tutorial.exception.custome.DuplicateTransactionException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.tutorial.dto.account.AccountDetails;
import com.example.tutorial.dto.account.AccountRequest;
import com.example.tutorial.dto.account.AccountResponse;
import com.example.tutorial.dto.transactions.TransactionRequest;
import com.example.tutorial.dto.transactions.TransactionResponse;
import com.example.tutorial.model.Account;
import com.example.tutorial.model.Transaction;
import com.example.tutorial.model.UserModel;
import com.example.tutorial.model.enums.Status;
import com.example.tutorial.model.enums.TransactionStatus;
import com.example.tutorial.model.enums.TransactionType;
import com.example.tutorial.model.pageable.PageableTransaction;
import com.example.tutorial.repository.AccountRepository;
import com.example.tutorial.repository.TransactionRepository;
import com.example.tutorial.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WalletService {

        private final AccountRepository accountRepository;
        private final TransactionRepository transactionRepository;
        private final UserRepository userRepository;

        public AccountDetails accountDetails(UserDetails userDetails) {
                UserModel user = userRepository.findByUsername(userDetails.getUsername())
                                .orElseThrow(() -> new UsernameNotFoundException("UserNotFound"));
                Account account = accountRepository.findByUserModel(user)
                                .orElseThrow(() -> new AccountNotFoundException("User Didn't Have Account Yet!"));
                return AccountDetails.builder()
                                .fullName(user.getFullName())
                                .balance(account.getBalance())
                                .currency(account.getCurrency())
                                .status(account.getStatus())
                                .build();
        }

        @SuppressWarnings("null")
        public AccountResponse createAccount(AccountRequest request, UserDetails userDetails) {
                final LocalDateTime createAt = LocalDateTime.now();
                UserModel user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow(()-> new UsernameNotFoundException("User Isn't Exists!"));
                Account account = Account.builder()
                                .balance(request.getBalance())
                                .currency(request.getCurrency())
                                .status(Status.ACTIVE)
                                .userModel(user)
                                .createAt(createAt)
                                .build();
                accountRepository.save(account);
                return AccountResponse.builder()
                                .message("Account Name : " + user.getFullName() + "\n Created At : " + createAt)
                                .build();
        }

        @SuppressWarnings("null")
        @Retryable(retryFor = {
                        ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100))
        @Transactional
        public TransactionResponse transferMoney(TransactionRequest request, UserDetails userDetails) {
                transactionRepository.findByIdempotencyKey(request.getIdempotencyKey()).ifPresent(existTx -> {
                        throw new DuplicateTransactionException("Duplicate transaction request");
                });
                UserModel receiver = userRepository.findByEmail(request.getReceiverEmail())
                                .orElseThrow(() -> new UsernameNotFoundException("Receiver Email is not found"));
                UserModel sender = userRepository.findByUsername(userDetails.getUsername())
                                .orElseThrow(() -> new UsernameNotFoundException("something went wrong"));
                Account receiverAccount = accountRepository.findByUserModel(receiver)
                                .orElseThrow(() -> new AccountNotFoundException("Receiver account not found"));
                Account senderAccount = accountRepository.findByUserModel(sender)
                                .orElseThrow(() -> new AccountNotFoundException("Sender account not found"));
                if (senderAccount.getBalance().compareTo(request.getAmount()) < 0) {
                        throw new IllegalStateException("You don't have enough Amount to complete the Transaction");
                }
                receiverAccount.setBalance(receiverAccount.getBalance().add(request.getAmount()));
                senderAccount.setBalance(senderAccount.getBalance().subtract(request.getAmount()));
                accountRepository.save(receiverAccount);
                accountRepository.save(senderAccount);
                Transaction transaction = Transaction.builder()
                                .sender(senderAccount)
                                .receiver(receiverAccount)
                                .amount(request.getAmount())
                                .createAt(Instant.now())
                                .type(TransactionType.TRANSFER)
                                .status(TransactionStatus.SUCCESS)
                                .idempotencyKey(request.getIdempotencyKey())
                                .build();
                transactionRepository.save(transaction);
                return TransactionResponse.builder()
                                .amount(request.getAmount())
                                .receiverFullname(receiverAccount.getUserModel().getFullName())
                                .senderFullname(senderAccount.getUserModel().getFullName())
                                .createAt(transaction.getCreateAt())
                                .status(TransactionStatus.SUCCESS)
                                .build();
        }

        @SuppressWarnings("null")
        @Retryable(retryFor = {
                        ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100))
        @Transactional
        public TransactionResponse deposit(UserDetails userDetails, TransactionRequest request) {
                transactionRepository.findByIdempotencyKey(request.getIdempotencyKey())
                        .ifPresent(existTs ->{throw  new DuplicateTransactionException("Transaction Already Requested."); } );
                Instant createAt = Instant.now();
                UserModel user = userRepository.findByUsername(userDetails.getUsername())
                                .orElseThrow(() -> new UsernameNotFoundException("user not found"));
                Account account = accountRepository.findByUserModel(user)
                                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
                account.setBalance(account.getBalance().add(request.getAmount()));
                accountRepository.save(account);
                Transaction transaction = Transaction.builder()
                                .sender(null)
                                .receiver(account)
                                .amount(request.getAmount())
                                .createAt(createAt)
                                .idempotencyKey(request.getIdempotencyKey())
                                .status(TransactionStatus.SUCCESS)
                                .type(TransactionType.DEPOSIT)
                                .build();
                transactionRepository.save(transaction);
                return TransactionResponse.builder()
                                .receiverFullname(account.getUserModel().getFullName())
                                .amount(account.getBalance())
                                .createAt(createAt)
                                .status(TransactionStatus.SUCCESS)
                                .build();
        }

        @SuppressWarnings("null")
        @Transactional
        @Retryable(retryFor = {
                        ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 100))
        public TransactionResponse withdrawal(TransactionRequest request, UserDetails userDetails) {
                transactionRepository.findByIdempotencyKey(request.getIdempotencyKey()).ifPresent(existTrans->{
                        throw new DuplicateTransactionException("Transaction Already Registered");
                });
                Instant createAt = Instant.now();
                UserModel user = userRepository.findByUsername(userDetails.getUsername())
                                .orElseThrow(() -> new UsernameNotFoundException("user not found"));
                Account account = accountRepository.findByUserModel(user)
                                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
                if (account.getBalance().compareTo(request.getAmount()) < 0)
                        throw new AmountNotEnoughException("Unable To Complete the Process");
                account.setBalance(account.getBalance().subtract(request.getAmount()));
                accountRepository.save(account);
                Transaction transaction = Transaction.builder()
                                .sender(account)
                                .receiver(null)
                                .amount(request.getAmount())
                                .createAt(createAt)
                                .idempotencyKey(request.getIdempotencyKey())
                                .status(TransactionStatus.SUCCESS)
                                .type(TransactionType.DEPOSIT)
                                .build();
                transactionRepository.save(transaction);
                return TransactionResponse.builder()
                                .senderFullname(account.getUserModel().getFullName())
                                .amount(account.getBalance())
                                .createAt(createAt)
                                .status(TransactionStatus.SUCCESS)
                                .build();
        }

        public PageableTransaction transactionHistory(UserDetails userDetails, int pageNo, int pageSize) {
                UserModel user = userRepository.findByUsername(userDetails.getUsername())
                                .orElseThrow(() -> new UsernameNotFoundException("UserNotFound"));
                Account account = accountRepository.findByUserModel(user)
                                .orElseThrow(() -> new AccountNotFoundException("Account Not Found"));
                Pageable pageable = PageRequest.of(pageNo, pageSize);
                Page<TransactionResponse> transactions = transactionRepository.findBySender(account, pageable)
                                .map(transaction -> TransactionResponse.builder()
                                                .senderFullname(transaction.getSender().getUserModel().getFullName())
                                                .receiverFullname(
                                                                transaction.getReceiver().getUserModel().getFullName())
                                                .amount(transaction.getAmount())
                                                .createAt(transaction.getCreateAt())
                                                .status(transaction.getStatus())
                                                .type(transaction.getType())
                                                .build());
                return PageableTransaction.builder()
                                .transactions(transactions.getContent())
                                .pageNo(transactions.getNumber())
                                .pageSize(transactions.getSize())
                                .totalElements(transactions.getTotalElements())
                                .totalPages(transactions.getTotalPages())
                                .last(transactions.isLast())
                                .build();
        }
}
