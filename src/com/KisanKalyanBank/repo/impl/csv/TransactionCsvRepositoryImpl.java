package com.KisanKalyanBank.repo.impl.csv;

import com.KisanKalyanBank.model.TransactionModel;
import com.KisanKalyanBank.model.TransactionType;
import com.KisanKalyanBank.repo.TransactionRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionCsvRepositoryImpl implements TransactionRepository {
    private final Path csvpath;

    public TransactionCsvRepositoryImpl(Path csvpath) {
        this.csvpath = csvpath;
        try {
            if (!Files.exists(csvpath)) {
                Files.createDirectories(csvpath.getParent());  // create data folder
                Files.createFile(csvpath);                     // create customers.csv
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addTransaction(TransactionModel t) throws IOException {
        List<TransactionModel> list = findAll();
        list.add(t);
        writeAll(list);
    }

    @Override
    public List<TransactionModel> getTransactionForAccount(String accountId, LocalDate from, LocalDate to) throws IOException{
        List<TransactionModel> result = new ArrayList<>();
        List<TransactionModel> all = findAll(); // load all transactions

        for (TransactionModel t : all) {

            if (!t.getAccountId().equals(accountId)) {
                continue;
            }

            LocalDate txDate = t.getTimestamp().toLocalDate();

            if ((txDate.isEqual(from) || txDate.isAfter(from)) && (txDate.isEqual(to) || txDate.isBefore(to))) {
                result.add(t);
            }
        }
        return result;
    }

    private List<TransactionModel> findAll() throws IOException{
        List<TransactionModel> list = new ArrayList<>();
        BufferedReader br = Files.newBufferedReader(csvpath);
        String line;
        while((line = br.readLine()) != null){
            if( !line.trim().isEmpty()){
                TransactionModel t = parseIntoTransaction(line);
                list.add(t);
            }
        }
        return list;
    }

    private TransactionModel parseIntoTransaction(String line){
        String[] word = line.split(",",-1);
        TransactionModel t = new TransactionModel();
        t.setId(word[0]);
        t.setAccountId(word[1]);
        t.setType(TransactionType.valueOf(word[2]));
        t.setAmount(Double.parseDouble(word[3]));
        t.setTimestamp(LocalDateTime.parse(word[4]));
        t.setNote(word[5]);

        return t;
    }

    private void writeAll(List<TransactionModel> list) throws IOException{
        BufferedWriter bw = Files.newBufferedWriter(csvpath);
        for(TransactionModel t : list){
            String line = t.getId()+","+
                    t.getAccountId()+","+
                    t.getType()+","+
                    t.getAmount()+","+
                    t.getTimestamp()+","+
                    t.getNote();
            bw.write(line);
            bw.newLine();
        }
        bw.close();
    }

}
