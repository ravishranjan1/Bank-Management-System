package com.KisanKalyanBank.model;

import java.time.LocalDate;

public abstract class AccountModel {
    private String accountId;
    private String customerId;
    private double balance;
    private boolean active;
    private LocalDate openedDate;
    private AccountType type;

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public void setOpenedDate(LocalDate openedDate) {
        this.openedDate = openedDate;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "AccountModel{" +
                "accountId='" + accountId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", balance=" + balance +
                ", active=" + active +
                ", openedDate=" + openedDate +
                '}';
    }
}
