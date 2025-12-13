package com.KisanKalyanBank.service.impl;

import com.KisanKalyanBank.exceptions.*;
import com.KisanKalyanBank.model.*;
import com.KisanKalyanBank.repo.AccountRepository;
import com.KisanKalyanBank.service.*;
import com.KisanKalyanBank.util.IdGenerator;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;
    private static final Logger log = Logger.getLogger(AccountServiceImpl.class.getName());
    private final Scanner sc = new Scanner(System.in);

    public AccountServiceImpl(AccountRepository accountRepository, TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    @Override
    public boolean createAccount(String customerId, AccountType type, double initialDeposit) {
        try {
            accountRepository.isAccountExist(customerId,type);

            AccountModel acc = null;
            boolean active = true;
            LocalDate openedDate = LocalDate.now();

            if(type == AccountType.SAVINGS){
                System.out.print("Enter  annualInterestRate : ");
                double annualInterestRate = sc.nextDouble();
                String accountId = IdGenerator.accountId();
                SavingsAccountModel s = new SavingsAccountModel();

                s.setAccountId(accountId);
                s.setCustomerId(customerId);
                s.setBalance(initialDeposit);
                s.setActive(active);
                s.setOpenedDate(openedDate);
                s.setAnnualInterestRate(annualInterestRate);
                s.setType(type);
                acc = s;

            } else if (type == AccountType.CHECKING) {
                System.out.print("Enter  OverDraftLimit : ");
                double overDraftLimit = sc.nextDouble();
                String accountId = IdGenerator.accountId();
                CheckingAccountModel c = new CheckingAccountModel();

                c.setAccountId(accountId);
                c.setCustomerId(customerId);
                c.setBalance(initialDeposit);
                c.setActive(active);
                c.setOpenedDate(openedDate);
                c.setOverDraftLimit(overDraftLimit);
                c.setType(type);
                acc = c;

            }
            else{
                log.info("Account Type Not Matched");
                return false;
            }

            try {
                accountRepository.createAccount(acc);
                log.info("Account Created Successfully");
                return true;
            } catch (IOException e) {
                e.printStackTrace();
                log.severe("IOException occurred, Account not added " + e.getMessage());
            } catch (AccountAlreadyPresentException e) {
                e.printStackTrace();
                log.severe("AccountAlreadyPresentException occurred "  + e.getMessage());
            }
        } catch (IOException e) {
            log.severe("IOException occurred "+e.getMessage());
        } catch(AccountAlreadyPresentException e){
            log.severe("AccountAlreadyPresentException Occurred, Account not created "+e.getMessage());
        }


        return false;
    }

    @Override
    public AccountModel getAccountById(String accountId) {
        AccountModel acc = null;
        try {
            acc = accountRepository.getAccountById(accountId);
            if(acc != null){
                log.info("Account found");
            }else{
                log.info("Account not found");
                throw new AccountNotFoundException("Account not found with accountId : "+accountId);
            }
        } catch (IOException e) {
            log.severe("IOException occurred, Account not found "+e.getMessage());
        } catch(AccountNotFoundException e){
            log.severe("AccountNotFoundException occurred, Account not found "+e.getMessage());
        }
        return acc;
    }

    @Override
    public List<AccountModel> findAll() {
        try {
            return accountRepository.findAll();
        } catch (IOException e) {
            log.severe("IOException occurred, Account not found "+e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean closedAccount(String accountId) {
        try {
            accountRepository.closedAccount(accountId);
            log.info("Account Closed successfully");
            return true;
        } catch (IOException e) {
            log.severe("IOException occurred, Account not closed ");
            throw new RuntimeException(e);
        } catch(AccountNotFoundException e){
            log.severe("AccountNotFoundException occurred, Account not cosed "+e.getMessage());
        }
        return false;
    }

    @Override
    public boolean deposit(String accountId, double amount) {
        AccountModel acc = null;

        try {
            if (amount <= 0) {
                throw new BankException("Amount must be in positive");
            }
             acc = accountRepository.getAccountById(accountId);
             double balance = acc.getBalance();
             balance = balance + amount;
             accountRepository.updateBalance(accountId, balance);
             log.info("Deposit Successful in account "+accountId);
            transactionService.addTransaction(accountId,TransactionType.DEPOSIT,amount,null);
             return true;
        } catch (IOException e) {
            log.severe("IOException occurred, Deposit unsuccessfully "+e.getMessage());
            throw new RuntimeException(e);
        } catch (AccountNotFoundException e) {
            log.severe("AccountNotFoundException occurred, Account not found " + e.getMessage());
        } catch(BankException e){
            log.severe("BankException occurred "+e.getMessage());
        }
        return false;
    }

    @Override
    public boolean withdraw(String accountId, double amount) {
        AccountModel acc = null;
        try {
            if (amount <= 0) {
                throw new BankException("Amount must be in positive");
            }
            acc = accountRepository.getAccountById(accountId);
            double balance = acc.getBalance();
            if(acc instanceof CheckingAccountModel){
                CheckingAccountModel c = (CheckingAccountModel)acc;
                double overDraftLimit = c.getOverDraftLimit();
                if (balance + overDraftLimit < amount) {
                    throw new InsufficientFundsException("Insufficient amount in your bank "+amount);
                }
                balance = balance-amount;
                accountRepository.updateBalance(accountId, balance);
                log.info("Withdrawal Successful from account : "+accountId);
                transactionService.addTransaction(accountId,TransactionType.WITHDRAWAL,amount,null);
                return true;

            }else if(acc instanceof SavingsAccountModel){
                if (amount > balance) {
                    throw new InsufficientFundsException("Insufficient amount in your bank "+amount);
                }
                balance = balance-amount;
                accountRepository.updateBalance(accountId, balance);
                log.info("Withdrawal Successful from account : "+accountId);
                return true;

            }else{
                log.severe("Not getting any account with id : "+accountId);
            }
        } catch (IOException e) {
            log.severe("IOException occurred, withdrawal unsuccessfully "+e.getMessage());
            throw new RuntimeException(e);
        } catch (AccountNotFoundException e){
            log.severe("AccountNotFoundException occurred, Account not found "+e.getMessage());
        }catch(InsufficientFundsException e){
            log.severe("InsufficientFundsException occurred,"+e.getMessage());
        } catch(BankException e){
            log.severe("BankException occurred, "+e.getMessage());
        }
        return false;
    }

    @Override
    public boolean transfer(String fromAccountId, String toAccountId, double amount) {
        try {
            accountRepository.getAccountById(fromAccountId);
            accountRepository.getAccountById(toAccountId);
            if(withdraw(fromAccountId, amount)){
                deposit(toAccountId, amount);
                transactionService.addTransaction(fromAccountId+"to"+toAccountId,TransactionType.TRANSFER,amount,null);
                return true;
            }
        } catch (IOException e) {
            log.severe("IOException occurred, Transfer unsuccessfully "+e.getMessage());
            throw new RuntimeException(e);
        } catch (AccountNotFoundException e){
            log.severe("AccountNotFoundException occurred, Account not found "+e.getMessage());
        }
        return false;
    }

    @Override
    public void applyMonthlyInterest() {
        List<AccountModel> list = findAll();
        for(AccountModel acc : list){
            if(acc instanceof SavingsAccountModel sav){
                double balance = sav.getBalance();
                double interest = sav.getAnnualInterestRate();
                double monthly = balance * (interest/100.0/ 12.0);
                balance = balance+monthly;
                try {
                    accountRepository.updateBalance(sav.getAccountId(), balance);
                    transactionService.addTransaction(sav.getAccountId(), TransactionType.DEPOSIT,monthly,"INTEREST");
                } catch (IOException e) {
                    log.severe("IOException occurred "+e.getMessage());
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
