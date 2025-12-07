package com.KisanKalyanBank.model;

public class CheckingAccountModel extends AccountModel{
    private double overDraftLimit;

    public double getOverDraftLimit() {
        return overDraftLimit;
    }

    public void setOverDraftLimit(double overDraftLimit) {
        this.overDraftLimit = overDraftLimit;
    }
}
