package com.KisanKalyanBank.service;

import com.KisanKalyanBank.model.AccountModel;
import com.KisanKalyanBank.model.AccountType;

import java.util.List;

public interface AccountService {

    boolean createAccount(String customerId, AccountType type, double initialDeposit);
    AccountModel getAccountById(String accountId);
    List<AccountModel> findAll();
    boolean closedAccount(String accountId);
    boolean deposit(String accountId, double amount);
    boolean withdraw(String accountId, double amount);
    boolean transfer(String fromAccountId, String toAccountId, double amount);
    void applyMonthlyInterest();

}
