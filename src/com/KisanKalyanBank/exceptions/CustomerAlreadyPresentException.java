package com.KisanKalyanBank.exceptions;

public class CustomerAlreadyPresentException extends Throwable{
    public CustomerAlreadyPresentException(String message) {
        super(message);
    }
}
