package com.KisanKalyanBank.service.impl;

import com.KisanKalyanBank.exceptions.CustomerAlreadyPresentException;
import com.KisanKalyanBank.exceptions.CustomerNotFoundException;
import com.KisanKalyanBank.model.CustomerModel;
import com.KisanKalyanBank.repo.CustomerRepository;
import com.KisanKalyanBank.service.CustomerService;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log =  Logger.getLogger(CustomerServiceImpl.class.getName());
    private final  CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public boolean addCustomer(CustomerModel c) {
        try {
            customerRepository.addCustomer(c);
            log.info("Customer added successfully");
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            log.severe("IOException occurred, Customer not added " + e.getMessage());
        } catch (CustomerAlreadyPresentException e) {
            e.printStackTrace();
            log.severe("CustomerAlreadyPresentException occurred "  + e.getMessage());
        }
        return false;
    }

    @Override
    public CustomerModel getCustomerById(String id) {
        CustomerModel c = null;
        try {
           c =  customerRepository.getCustomerById(id);
           if(c!=null){
               log.info("Customer Found ");
           }
           else {
               log.info("Customer Not Found ");
               throw new CustomerNotFoundException("Customer not Found with Id : "+id);
           }
        } catch (IOException e) {
            e.printStackTrace();
            log.severe("IOException occured, Customer not Found "+e.getMessage());
        } catch (CustomerNotFoundException e) {
            log.severe("CustomerNotFoundException occured, Customer not found");
        }
        return c;
    }

    @Override
    public List<CustomerModel> findAll() {
        try {
            return customerRepository.findAll();
        } catch (IOException e) {
            log.severe("IOException occured, Customer not Found "+e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean removeCustomerById(String id) {
        boolean isRemoved = false;
        try {
            customerRepository.removeCustomerById(id);
            log.info("Customer with Id "+id+" is removed Successfully" );
            isRemoved = true;
        } catch (IOException e) {
            log.severe("IOException occured, Customer not Found "+e.getMessage());
        } catch (CustomerNotFoundException e) {
            log.severe("CustomerNotFoundException occured, Customer not Found with Id "+e.getMessage());
        }
        return isRemoved;
    }

    @Override
    public boolean updateCustomer(CustomerModel c) {
        boolean isUpdate = false;
        try {
            customerRepository.updateCustomer(c);
            log.info("Customer updated Successfully" );
            isUpdate = true;
        } catch (IOException e) {
            log.severe("IOException occured, Customer not Found "+e.getMessage());
        } catch (CustomerNotFoundException e) {
            log.severe("CustomerNotFoundException occured, Customer not Found with Id "+e.getMessage());
        }

        return isUpdate;
    }

    @Override
    public boolean isCustomerPresent(String id){
        try {
            List<CustomerModel> list = customerRepository.findAll();
            for(CustomerModel x : list){
                if(x.getId().equals(id)){
                    log.info("Customer found with id : "+id);
                    return true;
                }
            }
        } catch (IOException e) {
            log.severe("IOException occured, Customer not Found "+e.getMessage());
        }
        return false;
    }

}
