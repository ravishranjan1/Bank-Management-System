package com.KisanKalyanBank.exceptions;

public class AccountAlreadyPresentException extends BankException{

    public AccountAlreadyPresentException(String message) {
        super(message);
    }
}
