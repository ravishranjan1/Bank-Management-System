package com.KisanKalyanBank.service.impl;

import com.KisanKalyanBank.model.TransactionModel;
import com.KisanKalyanBank.model.TransactionType;
import com.KisanKalyanBank.repo.CustomerRepository;
import com.KisanKalyanBank.repo.TransactionRepository;
import com.KisanKalyanBank.service.TransactionService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public void addTransaction(String accountId, TransactionType type, double amount, String note) {
        String id = UUID.randomUUID().toString();
        LocalDateTime timestamp = LocalDateTime.now();

        TransactionModel t = new TransactionModel();
        t.setId(id);
        t.setAccountId(accountId);
        t.setType(type);
        t.setAmount(amount);
        t.setTimestamp(timestamp);
        t.setNote(note);

        try {
            transactionRepository.addTransaction(t);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<TransactionModel> getTransactionForAccount(String accountId, LocalDate from, LocalDate to) {
        List<TransactionModel> list ;
        try {
            list=transactionRepository.getTransactionForAccount(accountId, from, to);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}
