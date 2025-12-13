package com.KisanKalyanBank.repo.impl.csv;

import com.KisanKalyanBank.exceptions.AccountAlreadyPresentException;
import com.KisanKalyanBank.exceptions.AccountNotFoundException;
import com.KisanKalyanBank.exceptions.BankException;
import com.KisanKalyanBank.model.*;
import com.KisanKalyanBank.repo.AccountRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AccountCsvRepositoryImpl implements AccountRepository {

    private final Path csvpath;
    private final String HEADER = "accountId,customerId,type,balance,active,overdraft,interestRate";

    public AccountCsvRepositoryImpl(Path csvpath) {
        this.csvpath = csvpath;
        try {
            if (!Files.exists(csvpath)) {
                Files.createDirectories(csvpath.getParent());  // create data folder
                Files.createFile(csvpath);                     // create accounts.csv
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void createAccount(AccountModel acc) throws IOException, AccountAlreadyPresentException {
        List<AccountModel> list = findAll();
        for(AccountModel a : list){
            if(a.getAccountId().equalsIgnoreCase(acc.getAccountId())){
                throw new AccountAlreadyPresentException("Account with Id "+acc.getAccountId()+" already exists in Bank");
            }
        }

        list.add(acc);
        ensureHeaderInFile();
        writeAll(list);
    }

    @Override
    public List<AccountModel> findAll() throws IOException{
        List<AccountModel> list = new ArrayList<>();
        BufferedReader br = Files.newBufferedReader(csvpath);

        String line = br.readLine(); // skip header
        while((line = br.readLine()) != null){
            if( !line.trim().isEmpty()){
                AccountModel a = parseIntoAccount(line);
                list.add(a);
            }
        }
        return list;
    }

    @Override
    public AccountModel getAccountById(String accountId) throws IOException, AccountNotFoundException{
        List<AccountModel> list = findAll();

        for(AccountModel acc : list){
            if(acc.getAccountId().equalsIgnoreCase(accountId)){
                return acc;
            }
        }
        return null;
    }

    @Override
    public void updateBalance (String accountId, double balance) throws IOException, AccountNotFoundException{
        boolean isFound = false;
        List<AccountModel> list = findAll();

        for(int i=0; i<list.size();i++){
            AccountModel x = (AccountModel) list.get(i);
            if(x.getAccountId().equalsIgnoreCase(accountId)){
                isFound = true;
                x.setBalance(balance);
                list.set(i,x);
            }
        }

        if(!isFound){
            throw new AccountNotFoundException("Account with Id "+accountId+" not Found for update");
        }

        writeAll(list);
    }

    @Override
    public void closedAccount(String accountId) throws IOException, AccountNotFoundException{
        List<AccountModel> list = findAll();
        boolean isRemoved = false;

        Iterator<AccountModel> iterator = list.iterator();
        while (iterator.hasNext()) {
            AccountModel acc = iterator.next();
            if (acc.getAccountId().equalsIgnoreCase(accountId)) {
                iterator.remove();
                isRemoved= true;
                break;
            }
        }
        if(!isRemoved){
            throw new AccountNotFoundException("Account with Id "+accountId+" not found for removal");
        }

        writeAll(list);
    }

    @Override
    public boolean isAccountExist(String customerId, AccountType accType) throws IOException, AccountAlreadyPresentException{
        List<AccountModel> list = findAll();
        for(AccountModel acc : list){
            if(acc.getCustomerId().equalsIgnoreCase(customerId) && acc.getType().equals(accType)){
                throw new AccountAlreadyPresentException("Customer with this Id : "+customerId+" and AccountType "+accType+" already present");
            }
        }
        return false;
    }


    private AccountModel parseIntoAccount(String line) throws BankException{
        String[] word = line.split(",", -1);
        AccountModel a = null;
        if(word[2].equalsIgnoreCase("SAVINGS")){
            SavingsAccountModel s = new SavingsAccountModel();
            s.setAccountId(word[0]);
            s.setCustomerId(word[1]);
            s.setBalance(Double.parseDouble(word[3]));
            s.setActive(Boolean.parseBoolean(word[4]));
            s.setAnnualInterestRate(Double.parseDouble(word[6]));
            a=s;
        }
        else if(word[2].equalsIgnoreCase("CHECKING")){
            CheckingAccountModel c = new CheckingAccountModel();
            c.setAccountId(word[0]);
            c.setCustomerId(word[1]);
            c.setBalance(Double.parseDouble(word[3]));
            c.setActive(Boolean.parseBoolean(word[4]));
            c.setOverDraftLimit(Double.parseDouble(word[5]));
            a=c;
        }
        else{
            throw new BankException("Account Type not Matched");
        }
        return a;
    }



    private void writeAll(List<AccountModel> list) throws IOException{
        ensureHeaderInFile();
        BufferedWriter bw = Files.newBufferedWriter(
                csvpath,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE,
                StandardOpenOption.CREATE);
        bw.write(HEADER);
        bw.newLine();

        for(AccountModel acc : list){
            String line ="";
            if(acc instanceof SavingsAccountModel){
                line = acc.getAccountId()+","+
                        acc.getCustomerId()+","+
                        AccountType.SAVINGS+","+
                        acc.getBalance()+","+
                        acc.isActive()+","+
                        0.0+","+
                        ((SavingsAccountModel) acc).getAnnualInterestRate();
            }
            else if(acc instanceof CheckingAccountModel){
                line = acc.getAccountId()+","+
                        acc.getCustomerId()+","+
                        AccountType.CHECKING+","+
                        acc.getBalance()+","+
                        acc.isActive()+","+
                        ((CheckingAccountModel) acc).getOverDraftLimit()+","+
                        0.0;
            }
            bw.write(line);
            bw.newLine();
        }
        bw.close();
    }

    private void ensureHeaderInFile() throws IOException{
        if(Files.notExists(csvpath)){
            Files.createDirectories(csvpath.getParent());
            BufferedWriter bw = Files.newBufferedWriter(csvpath);
            bw.write(HEADER);
            bw.newLine();
            bw.close();
        }
    }
}
