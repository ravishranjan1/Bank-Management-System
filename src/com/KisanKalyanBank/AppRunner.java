package com.KisanKalyanBank;

import com.KisanKalyanBank.handler.AccountHandler;
import com.KisanKalyanBank.handler.CustomerHandler;
import com.KisanKalyanBank.model.TransactionModel;
import com.KisanKalyanBank.service.TransactionService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class AppRunner {
    private final CustomerHandler customerHandler;
    private final AccountHandler accountHandler;
    private final TransactionService transactionService;

    public AppRunner(CustomerHandler customerHandler, AccountHandler accountHandler , TransactionService transactionService){
        this.customerHandler = customerHandler;
        this.accountHandler = accountHandler;
        this.transactionService = transactionService;
    }

    public void run(){
        Scanner sc = new Scanner(System.in);
        System.out.println("Welcome to KisanKalyanBank");
        printHelp();
        boolean running = true;
        while(running){
            System.out.println("\n> ");
            String command = sc.nextLine().trim();
            try{
                String normalizedCommand = command.trim().toLowerCase();
                switch(normalizedCommand){
                    case "help" -> printHelp();
                    case "register-customer" -> customerHandler.handleAddCustomer(sc);
                    case "list-customers" -> customerHandler.handleAllCustomers();
                    case "find-customer" -> customerHandler.handleCustomerById(sc);
                    case "update-customer" -> customerHandler.handleUpdateCustomerById(sc);
                    case "delete-customer" -> customerHandler.handleRemovedCustomerById(sc);
                    case "create-account" -> accountHandler.handleCreateAccount(sc);
                    case "get-account" -> accountHandler.handleGetAccountById(sc);
                    case "list-accounts" -> accountHandler.handleAllAccounts();
                    case "close-account" -> accountHandler.handleClosedAccount(sc);
                    case "deposit"  -> accountHandler.handleDeposit(sc);
                    case "withdraw" -> accountHandler.handleWithdraw(sc);
                    case "transfer"  -> accountHandler.handleTransfer(sc);
                    case "apply-interest"  -> accountHandler.handleApplyInterest();
                    case "statement-account"  -> showStatement(sc);

                    case "exit", "quit" -> running = false;
                    default ->
                            System.out.println("Unknown command. Type 'help' for list.");
                }
            }catch (Exception e){
                System.out.println("Unexpected Error: "+e.getMessage());
            }
        }
    }

    private void printHelp() {
        System.out.println("Commands:");
        System.out.println("  register-customer     - add a new Customer");
        System.out.println("  list-customer         - list all Customer details");
        System.out.println("  find-customer         - find Customer by Id");
        System.out.println("  update-customerById   - update product by Sku");
        System.out.println("  delete-customerById   - delete product by Id");
        System.out.println("  create-account        - create a new account");
        System.out.println("  get-account           - get Account detail");
        System.out.println("  list-accounts         - list all accounts details");
        System.out.println("  close-account         - closed an account");
        System.out.println("  Deposit               - deposit money in account");
        System.out.println("  withdraw              - withdraw money from account");
        System.out.println("  transfer              - transfer money from one account to other account");
        System.out.println("  apply-interest        - apply monthly interest to all savings account");
        System.out.println("  statement-account     - show balance and transactions");

        System.out.println("  help                  - show this help");
        System.out.println("  exit / quit           - exit application");
    }

    private void showStatement(Scanner sc){
        System.out.print("Enter accountId : ");
        String accountId = sc.nextLine().trim();

        System.out.print("Enter from date (yyyy-MM-dd): ");
        String input1 = sc.nextLine();
        LocalDate date1 = LocalDate.parse(input1);

        System.out.print("Enter to date (yyyy-MM-dd): ");
        String input2 = sc.nextLine();
        LocalDate date2 = LocalDate.parse(input2);

        List<TransactionModel> list = transactionService.getTransactionForAccount(accountId, date1, date2);

        for(TransactionModel t : list){
            System.out.println(t);
        }
    }




}
