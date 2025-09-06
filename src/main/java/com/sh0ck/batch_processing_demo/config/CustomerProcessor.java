package com.sh0ck.batch_processing_demo.config;

import com.sh0ck.batch_processing_demo.entity.Customer;
import org.springframework.batch.item.ItemProcessor;

public class CustomerProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) throws Exception {
        // Filter out invalid emails, else return the item
        if (customer.getEmail() == null || customer.getEmail().isBlank()) {
            return null; // skip bad record
        }
        // Transform or clean data if needed
        customer.setFirstName(customer.getFirstName().trim());
        customer.setLastName(customer.getLastName().trim());
        return customer; // keep this item
    }
}
