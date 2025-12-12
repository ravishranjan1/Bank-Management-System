package com.KisanKalyanBank.util;

import java.io.*;
import java.nio.file.Files;

public class IdGenerator {
    private static final String customer_Id_File = "D:\\Project\\Bank_Management_System\\BankManagement\\data\\customer-seq.txt";
    private static final String account_Id_File = "D:\\Project\\Bank_Management_System\\BankManagement\\data\\account-seq.txt";

    private static int readLastNumber(String filePath){
        try{
            BufferedReader br = new BufferedReader(new FileReader(filePath));
            return Integer.parseInt(br.readLine().trim());
        }catch(Exception e){
            return 100;
        }
    }

    private static void saveLastNumber(String filePath,int num){
        try(FileWriter fw = new FileWriter(filePath, false)) {
            fw.write(String.valueOf(num));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String customerId(){
        int last = readLastNumber(customer_Id_File);
        int next = last+1;
        saveLastNumber(customer_Id_File,next);
        return "C"+next;
    }

    public static String accountId(){
        int last = readLastNumber(account_Id_File);
        int next = last+1;
        saveLastNumber(account_Id_File,next);
        return "A"+next;
    }

}
