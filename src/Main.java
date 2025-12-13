import com.KisanKalyanBank.AppRunner;
import com.KisanKalyanBank.handler.AccountHandler;
import com.KisanKalyanBank.handler.CustomerHandler;
import com.KisanKalyanBank.repo.*;
import com.KisanKalyanBank.repo.impl.csv.*;
import com.KisanKalyanBank.service.*;
import com.KisanKalyanBank.service.impl.*;

import java.nio.file.Path;
import java.nio.file.Paths;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        Path dataDir = Paths.get("D:\\Project\\Bank_Management_System\\BankManagement\\data");

        CustomerRepository customerRepository = new CustomerCsvRepositoryImpl(dataDir.resolve("customers.csv"));
        CustomerService customerService = new CustomerServiceImpl(customerRepository);
        CustomerHandler customerHandler = new CustomerHandler(customerService);


        TransactionRepository transactionRepository = new TransactionCsvRepositoryImpl(dataDir.resolve("transaction.csv"));
        TransactionService transactionService = new TransactionServiceImpl(transactionRepository);

        AccountRepository accountRepository = new AccountCsvRepositoryImpl(dataDir.resolve("accounts.csv"));
        AccountService accountService = new AccountServiceImpl(accountRepository, transactionService);
        AccountHandler accountHandler = new AccountHandler(accountService, customerService);

        AppRunner app = new AppRunner(customerHandler, accountHandler, transactionService);
        app.run();
    }
}