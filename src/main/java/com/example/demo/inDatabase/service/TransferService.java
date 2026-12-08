package com.example.demo.inDatabase.service;

import com.example.demo.inDatabase.dto.TransferRequest;
import com.example.demo.inDatabase.dto.TransferResponse;
import com.example.demo.inDatabase.exception.AccountNotFoundException;
import com.example.demo.inDatabase.model.Account;
import com.example.demo.inDatabase.model.Transfer;
import com.example.demo.inDatabase.repository.AccountRepository;
import com.example.demo.inDatabase.repository.TransferRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class TransferService {
    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;

    public TransferService(TransferRepository transferRepository, AccountRepository accountRepository) {
        this.transferRepository = transferRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public Transfer transfer(TransferRequest request) {
        if (request == null || request.fromAccountId() == null || request.toAccountId() == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        if (request.toAccountId().equals(request.fromAccountId())) {
            throw new IllegalArgumentException("Cannot transfer to same account");
        }

        boolean fromFirst = request.fromAccountId().compareTo(request.toAccountId()) < 0;

        Account first = accountRepository.findAccountPessimisticLock(fromFirst ? request.fromAccountId() : request.toAccountId()).orElseThrow(
                () -> new AccountNotFoundException("Account not found")
        );
        Account second = accountRepository.findAccountPessimisticLock(fromFirst ? request.toAccountId() : request.fromAccountId()).orElseThrow(
                () -> new AccountNotFoundException("Account not found")
        );

        Account fromAccount = fromFirst ? first : second;
        Account toAccount = fromFirst ? second : first;


        Transfer transfer = new Transfer(UUID.randomUUID(), fromAccount.getId(), toAccount.getId(), request.amount());
        transferRepository.save(transfer);

        fromAccount.subtractBalance(request.amount());
        toAccount.addBalance(request.amount());

        return transfer;
    }

    public List<TransferResponse> getTransfers() {
        List<Transfer> transfers = transferRepository.findAll();

        return transfers.stream().map(TransferResponse::from).toList();
    }

}
