package com.KisanKalyanBank.handler;

import com.KisanKalyanBank.exceptions.CustomerNotFoundException;
import com.KisanKalyanBank.model.*;
import com.KisanKalyanBank.service.*;

import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class AccountHandler {
    private final AccountService accountService;
    private final CustomerService customerService;
    private static final Logger log =  Logger.getLogger(AccountHandler.class.getName());

    public AccountHandler(AccountService accountService, CustomerService customerService) {
        this.accountService = accountService;
        this.customerService = customerService;
    }

    public void handleCreateAccount(Scanner sc) throws Exception{
        boolean res = false;

        System.out.print("Enter Customer Id : ");
        String customerId = sc.nextLine().trim();

        if(customerService.isCustomerPresent(customerId)){
            System.out.println("Customer with id : "+customerId+" is Found successFully");

            System.out.print("Enter InitialDeposit : ");
            double initialDeposit = sc.nextDouble();
            sc.nextLine();

            System.out.print("Enter account Type(SAVINGS/CHECKING) : ");
            String strType = sc.nextLine().trim();
            AccountType type = AccountType.valueOf(strType.toUpperCase());


            res = accountService.createAccount(customerId, type, initialDeposit);

            if(res){
                System.out.println("Account created.");
            }else{
                System.out.println("Account not created");
            }
        }else{
            System.out.println("Customer with id : "+customerId+" is not Found");
            try {
                throw new CustomerNotFoundException("Customer with id : "+customerId+" is not Found");
            } catch (CustomerNotFoundException e) {
                log.severe("CustomerNotFoundException occurred, Customer not found");
            }
        }
    }

    public void handleGetAccountById(Scanner sc){
        System.out.print("Enter accountId : ");
        String accountId = sc.nextLine();

        AccountModel acc = accountService.getAccountById(accountId);
        if(acc == null){
            System.out.println("Account is not found with Id : "+accountId);
            return;
        }
        System.out.println();
        System.out.println("accountId  | customerId  |type        |balance                   |active  | overdraft | interestRate");
        System.out.println("-----------------------------------------------------------------------------------");
        if(acc instanceof SavingsAccountModel s){
            System.out.printf("%-10s |%-12s |%-11s |%-25s |%-7s |%-10s |%-6s%n",
                    s.getAccountId(),
                    s.getCustomerId(),
                    AccountType.SAVINGS,
                    s.getBalance(),
                    s.isActive(),
                    0.0,
                    s.getAnnualInterestRate());
        }else{
            CheckingAccountModel c = (CheckingAccountModel)acc;
            System.out.printf("%-10s |%-12s |%-11s |%-25s |%-7s |%-10s |%-6s%n",
                    c.getAccountId(),
                    c.getCustomerId(),
                    AccountType.CHECKING,
                    c.getBalance(),
                    c.isActive(),
                    c.getOverDraftLimit(),
                    0.0);
        }
    }

    public void handleAllAccounts() throws Exception{
        List<AccountModel> accounts = accountService.findAll();
        if(accounts.isEmpty()){
            System.out.println("No Accounts");
            return;
        }
        System.out.println("accountId  | customerId  |type        |balance                   |active  | overdraft | interestRate");
        System.out.println("-----------------------------------------------------------------------------------");
        int i;
        for(i=0;i<accounts.size();i++){
            AccountModel acc = accounts.get(i);
            if(acc instanceof SavingsAccountModel s){
                System.out.printf("%-10s |%-12s |%-11s |%-25s |%-7s |%-10s |%-6s%n",
                        s.getAccountId(),
                        s.getCustomerId(),
                        AccountType.SAVINGS,
                        s.getBalance(),
                        s.isActive(),
                        0.0,
                        s.getAnnualInterestRate());
            }else{
                CheckingAccountModel c = (CheckingAccountModel)acc;
                System.out.printf("%-10s |%-12s |%-11s |%-25s |%-7s |%-10s |%-6s%n",
                        c.getAccountId(),
                        c.getCustomerId(),
                        AccountType.CHECKING,
                        c.getBalance(),
                        c.isActive(),
                        c.getOverDraftLimit(),
                        0.0);
            }
        }
    }

    public void handleClosedAccount(Scanner sc){
        System.out.print("Enter accountId : ");
        String accountId = sc.nextLine();

        boolean res = false;
        res = accountService.closedAccount(accountId);
        if(res){
            System.out.println("Account closed successfully");
        }else{
            System.out.println("Account did not close");
        }
    }

    public void handleDeposit(Scanner sc){
        boolean res = false;

        System.out.print("Enter accountId : ");
        String accountId = sc.nextLine();

        System.out.print("Enter amount : ");
        double amount = sc.nextDouble();

        res = accountService.deposit(accountId, amount);

        if(res){
            System.out.println("Your deposit has been completed");
        }else{
            System.out.println("Deposit Failed");
        }
    }

    public void handleWithdraw(Scanner sc){
        boolean res = false;

        System.out.print("Enter accountId : ");
        String accountId = sc.nextLine();

        System.out.print("Enter amount : ");
        double amount = sc.nextDouble();

        res = accountService.withdraw(accountId, amount);

        if(res){
            System.out.println("Your withdraw has been completed");
        }else{
            System.out.println("withdraw failed");
        }
    }

    public void handleTransfer(Scanner sc){
        System.out.print("Enter fromAccountId : ");
        String fromAccountId = sc.nextLine();

        System.out.print("Enter toAccountId : ");
        String toAccountId = sc.nextLine();

        System.out.print("Enter amount : ");
        double amount = sc.nextDouble();

        boolean res = false;
        res = accountService.transfer(fromAccountId, toAccountId,amount);

        if(res){
            System.out.println("Transfer successfully");
        }else{
            System.out.println("Transfer Failed");
        }
    }

    public void handleApplyInterest(){
        accountService.applyMonthlyInterest();
    }

}
