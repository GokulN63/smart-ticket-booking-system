package com.smartticket.customer_service.repository;

import com.smartticket.customer_service.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    Optional<Customer> findByAuthSubject(String authSubject);

    boolean existsByAuthSubject(String authSubject);
}