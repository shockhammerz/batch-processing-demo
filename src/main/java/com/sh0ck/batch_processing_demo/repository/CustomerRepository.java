package com.sh0ck.batch_processing_demo.repository;

import com.sh0ck.batch_processing_demo.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer,Integer> {
}
