package com.KisanKalyanBank.repo.impl.csv;

import com.KisanKalyanBank.exceptions.CustomerAlreadyPresentException;
import com.KisanKalyanBank.exceptions.CustomerNotFoundException;
import com.KisanKalyanBank.model.CustomerModel;
import com.KisanKalyanBank.repo.CustomerRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CustomerCsvRepositoryImpl implements CustomerRepository {
    private final Path csvpath;
    private final String HEADER = "id,name,phone,email";

    public CustomerCsvRepositoryImpl(Path csvpath) {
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
    public void addCustomer(CustomerModel c) throws IOException, CustomerAlreadyPresentException {
        List <CustomerModel> list = findAll();

        for(CustomerModel x : list){
            if(x.getId().equalsIgnoreCase(c.getId())){
                throw new CustomerAlreadyPresentException("Customer with ID " + c.getId() + " already exists");
            }else if(x.getPhone().equalsIgnoreCase(c.getPhone())){
                throw new CustomerAlreadyPresentException("Customer with this Phone : "+c.getPhone()+" already present");
            } else if (x.getEmail().equalsIgnoreCase(c.getEmail())) {
                throw new CustomerAlreadyPresentException("Customer with this Email : "+c.getEmail()+" already present");
            }
        }

        list.add(c);
        ensureHeaderInFile();
        writeAll(list);
    }

    @Override
    public CustomerModel getCustomerById(String id) throws IOException, CustomerNotFoundException{
        List<CustomerModel> list = findAll();
        boolean isFound = false;
        CustomerModel c = null;

        for(CustomerModel x : list){
            if(x.getId().equalsIgnoreCase(id)){
                c = x;
                isFound = true;
            }
        }
        if(!isFound){
            throw new CustomerNotFoundException("Customer with id " + id + " not found");
        }

        return c;
    }

    @Override
    public void removeCustomerById(String id) throws IOException, CustomerNotFoundException {
        List<CustomerModel> list = findAll();
        boolean isRemoved = false;

        Iterator<CustomerModel> iterator = list.iterator();
        while (iterator.hasNext()) {
            CustomerModel c = iterator.next();
            if (c.getId().equalsIgnoreCase(id)) {
                iterator.remove();
                isRemoved = true;
                break;
            }
        }
        if(!isRemoved){
            throw new CustomerNotFoundException("Customer with id " + id + " not found for removal");
        }
        writeAll(list);
    }

    @Override
    public void updateCustomer(CustomerModel c) throws IOException, CustomerNotFoundException {
        List<CustomerModel> list = findAll();
        boolean isFound = false;
        for(int i=0; i<list.size();i++){
            CustomerModel x = (CustomerModel) list.get(i);
            if(x.getId().equalsIgnoreCase(c.getId())){
                isFound = true;
                x.setName(c.getName());
                x.setPhone(c.getPhone());
                x.setEmail(c.getEmail());
                list.set(i, x);
            }
        }
        if(!isFound){
            throw new CustomerNotFoundException("Customer with this id : "+c.getId()+"not Found");
        }
        writeAll(list);
    }

    @Override
    public List<CustomerModel> findAll() throws IOException {

        List <CustomerModel> list = new ArrayList<CustomerModel>();

        BufferedReader br = Files.newBufferedReader(csvpath);

        String line = br.readLine(); // remove header
        while((line = br.readLine()) != null){
            if( !line.trim().isEmpty()){
                CustomerModel m = parseIntoCustomer(line);
                list.add(m);
            }
        }
        return list;
    }

    private CustomerModel parseIntoCustomer(String line){
        String[] word = line.split(",", -1);
        CustomerModel c = new CustomerModel ();
        c.setId(word[0]);
        c.setName(word[1]);
        c.setPhone(word[2]);
        c.setEmail(word[3]);

        return c;
    }

    private void writeAll(List<CustomerModel> list) throws IOException{
        ensureHeaderInFile();
        BufferedWriter bw = Files.newBufferedWriter(csvpath);
        bw.write(HEADER);
        bw.newLine();

        for(CustomerModel c : list){
            String line = c.getId() + "," +
                    c.getName() + "," +
                    c.getPhone() + "," +
                    c.getEmail();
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
