package com.smartticket.customer_service.service;

import com.smartticket.customer_service.dto.CustomerRequest;
import com.smartticket.customer_service.dto.CustomerResponse;
import com.smartticket.customer_service.entity.Customer;
import com.smartticket.customer_service.exception.CustomerAlreadyExistsException;
import com.smartticket.customer_service.exception.CustomerNotFoundException;
import com.smartticket.customer_service.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse createProfile(
            String authSubject,
            CustomerRequest request) {

        if (customerRepository.existsByAuthSubject(authSubject)) {
            throw new CustomerAlreadyExistsException(
                "Customer profile already exists"
            );
        }

        Customer customer = new Customer();

        customer.setAuthSubject(authSubject);

        updateFields(customer, request);

        Customer savedCustomer =
                customerRepository.saveAndFlush(customer);

        return mapToResponse(savedCustomer);
    }

    public CustomerResponse getProfile(String authSubject) {

        Customer customer = findCustomer(authSubject);

        return mapToResponse(customer);
    }

    @Transactional
    public CustomerResponse updateProfile(
            String authSubject,
            CustomerRequest request) {

        Customer customer = findCustomer(authSubject);

        updateFields(customer, request);

        Customer updatedCustomer =
                customerRepository.saveAndFlush(customer);

        return mapToResponse(updatedCustomer);
    }

    @Transactional
    public void deleteProfile(String authSubject) {

        Customer customer = findCustomer(authSubject);

        customerRepository.delete(customer);
    }

    private Customer findCustomer(String authSubject) {

        return customerRepository
                .findByAuthSubject(authSubject)
                .orElseThrow(() ->
                    new CustomerNotFoundException(
                        "Customer profile not found"
                    )
                );
    }

    private void updateFields(
            Customer customer,
            CustomerRequest request) {

        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setPhoneNumber(request.phoneNumber());

        customer.setCity(
            request.city() == null
                ? null
                : request.city().trim()
        );
    }

    private CustomerResponse mapToResponse(Customer customer) {

        return new CustomerResponse(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            customer.getPhoneNumber(),
            customer.getCity(),
            customer.getCreatedAt(),
            customer.getUpdatedAt()
        );
    }
}