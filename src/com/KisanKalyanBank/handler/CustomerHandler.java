package com.KisanKalyanBank.handler;

import com.KisanKalyanBank.model.CustomerModel;
import com.KisanKalyanBank.service.CustomerService;
import com.KisanKalyanBank.util.IdGenerator;

import java.util.List;
import java.util.Scanner;

public class CustomerHandler {
    private final CustomerService customerService;

    public CustomerHandler(CustomerService customerService) {
        this.customerService = customerService;
    }

    public void handleAddCustomer(Scanner sc) throws Exception {
        //System.out.print("Id : ");
        String id = IdGenerator.customerId();

        System.out.print("Name : ");
        String name = sc.nextLine().trim();

        System.out.print("Phone : ");
        String phone = sc.nextLine().trim();

        System.out.print("Email : ");
        String email = sc.nextLine();//.trim();

        CustomerModel c = new CustomerModel();
        c.setId(id);
        c.setName(name);
        c.setPhone(phone);
        c.setEmail(email);

        boolean res = customerService.addCustomer(c);
        if(res){
            System.out.println("Customer added.");
        }else{
            System.out.println("Customer not added");
        }

    }

    public void handleAllCustomers() throws Exception{
        List<CustomerModel> customers = customerService.findAll();
        if(customers.isEmpty()){
            System.out.println("No Customers");
            return;
        }
        System.out.println("ID     | Name                | Phone      | Email                   ");
        System.out.println("------------------------------------------------------");
        int i;
        for(i=0;i<customers.size();i++){
            CustomerModel c = customers.get(i);
            System.out.printf("%-6s |%-20s |%-11s |%-20s%n",
                    c.getId(),
                    c.getName(),
                    c.getPhone(),
                    c.getEmail());
        }

    }

    public void handleCustomerById(Scanner sc){
        System.out.print("Enter Id Customer : ");
        String id = sc.nextLine().trim();

        CustomerModel c = customerService.getCustomerById(id);
        if(c==null){
            System.out.println("Customer Not Found with Id : "+id);
            return;
        }
        System.out.println();

        System.out.println("ID     | Name                | Phone      | Email                   ");
        System.out.println("------------------------------------------------------");
        System.out.printf("%-6s |%-20s |%-11s |%-20s%n",
                c.getId(),
                c.getName(),
                c.getPhone(),
                c.getEmail()
        );

    }

    public void handleUpdateCustomerById(Scanner sc){
        System.out.print("Enter Id : ");
        String id = sc.nextLine().trim();

        CustomerModel c = customerService.getCustomerById(id);
        if(c == null){
            System.out.println("Customer Not Found with Id : "+id);
            return;
        }

        System.out.println();
        System.out.print("Enter name : ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Phone : ");
        String phone = sc.nextLine().trim();

        System.out.print("Enter Email : ");
        String email = sc.nextLine().trim();

        c.setName(name);
        c.setPhone(phone);
        c.setEmail(email);

        boolean res = customerService.updateCustomer(c);
        if(res){
            System.out.println("Customer with id "+id+" updated successfully");
        }
        else{
            System.out.println("Customer Not Found");
        }
    }

    public void handleRemovedCustomerById(Scanner sc){
        System.out.print("Enter Id : ");
        String id = sc.nextLine().trim();

        CustomerModel c = customerService.getCustomerById(id);
        if(c == null){
            System.out.println("Customer Not Found with Id : "+id);
            return;
        }
        boolean res = customerService.removeCustomerById(id);
        if(res){
            System.out.println("Customer with id "+id+" removed successfully");
        }else{
            System.out.println("Customer Not Found");
        }
    }


}
