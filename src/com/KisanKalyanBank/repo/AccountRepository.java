package com.KisanKalyanBank.repo;

import com.KisanKalyanBank.exceptions.AccountAlreadyPresentException;
import com.KisanKalyanBank.exceptions.AccountNotFoundException;
import com.KisanKalyanBank.model.AccountModel;
import com.KisanKalyanBank.model.AccountType;

import java.io.IOException;
import java.util.List;

public interface AccountRepository {
    void createAccount(AccountModel acc) throws IOException;
    List<AccountModel> findAll() throws IOException;
    AccountModel getAccountById(String accountId) throws IOException;
    void updateBalance (String accountId, double balance) throws IOException, AccountNotFoundException;
    void closedAccount(String accountId) throws IOException, AccountNotFoundException;
    boolean isAccountExist(String customerId, AccountType accType) throws IOException, AccountAlreadyPresentException;
}
