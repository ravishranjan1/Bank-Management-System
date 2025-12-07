package com.KisanKalyanBank.repo;

import com.KisanKalyanBank.exceptions.CustomerAlreadyPresentException;
import com.KisanKalyanBank.exceptions.CustomerNotFoundException;
import com.KisanKalyanBank.model.CustomerModel;

import java.io.IOException;
import java.util.List;

public interface CustomerRepository {
    void addCustomer(CustomerModel c) throws IOException, CustomerAlreadyPresentException;
    CustomerModel getCustomerById(String id) throws IOException,CustomerNotFoundException;
    void removeCustomerById(String id) throws IOException, CustomerNotFoundException;
    void updateCustomer(CustomerModel c) throws IOException, CustomerNotFoundException;
    List<CustomerModel> findAll() throws IOException;

}
