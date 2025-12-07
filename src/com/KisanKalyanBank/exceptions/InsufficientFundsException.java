package com.KisanKalyanBank.exceptions;

public class InsufficientFundsException extends BankException{
    public InsufficientFundsException(String message) {
        super(message);
    }
}
