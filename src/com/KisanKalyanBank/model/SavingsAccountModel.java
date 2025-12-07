package com.KisanKalyanBank.model;

public class SavingsAccountModel extends AccountModel{
    private double annualInterestRate;

    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(double annualInterestRate) {
        this.annualInterestRate = annualInterestRate;
    }


}
