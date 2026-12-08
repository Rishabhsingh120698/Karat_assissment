
package com.discover.authorization.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.discover.authorization.entity.Customer;
import com.discover.authorization.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // CREATE CUSTOMER
    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    // GET ALL CUSTOMERS
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // GET CUSTOMER BY ID
    public Optional<Customer> getCustomerById(Long customerId) {
        return customerRepository.findById(customerId);
    }

    // UPDATE CUSTOMER
    public Optional<Customer> updateCustomer(
            Long customerId, Customer updatedCustomer) {

        return customerRepository.findById(customerId)
                .map(existingCustomer -> {

                    existingCustomer.setFirstName(
                            updatedCustomer.getFirstName());

                    existingCustomer.setLastName(
                            updatedCustomer.getLastName());

                    existingCustomer.setEmail(
                            updatedCustomer.getEmail());

                    existingCustomer.setPhoneNumber(
                            updatedCustomer.getPhoneNumber());

                    return customerRepository.save(existingCustomer);
                });
    }

    // DELETE CUSTOMER
    public boolean deleteCustomer(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            return false;
        }

        customerRepository.deleteById(customerId);
        return true;
    }
}
