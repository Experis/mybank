package no.experis.bgo.mybank.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import no.experis.bgo.mybank.model.CustomerEntity;
import no.experis.bgo.mybank.model.CustomerStatus;
import no.experis.bgo.mybank.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing {@link CustomerEntity} entities.
 * Provides business logic and data access operations for customer management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * Creates a new customer.
     *
     * @param customer the customer to create
     * @return the created customer
     * @throws IllegalArgumentException if customer email already exists
     */
    @Transactional
    public CustomerEntity create(CustomerEntity customer) {
        log.debug("Creating new customer: {}", customer);

        if (customerRepository.existsByEmail(customer.email())) {
            throw new IllegalArgumentException("Customer with email " + customer.email() + " already exists");
        }

        // Ensure new customers are created with ACTIVE status
        customer.status(CustomerStatus.ACTIVE);

        CustomerEntity savedCustomer = customerRepository.save(customer);
        log.info("Created customer with id: {}", savedCustomer.id());
        return savedCustomer;
    }

    /**
     * Retrieves a customer by ID.
     *
     * @param id the customer ID
     * @return the customer if found
     */
    @Transactional(readOnly = true)
    public Optional<CustomerEntity> findById(Long id) {
        log.debug("Finding customer by id: {}", id);
        return customerRepository.findById(id);
    }

    /**
     * Retrieves a customer by email address.
     *
     * @param email the customer's email
     * @return the customer if found
     */
    @Transactional(readOnly = true)
    public Optional<CustomerEntity> findByEmail(String email) {
        log.debug("Finding customer by email: {}", email);
        return customerRepository.findByEmail(email);
    }

    /**
     * Retrieves all customers.
     *
     * @return list of all customers
     */
    @Transactional(readOnly = true)
    public List<CustomerEntity> findAll() {
        log.debug("Finding all customers");
        return customerRepository.findAll();
    }

    /**
     * Finds customers by status.
     *
     * @param status the customer status to filter by
     * @return list of customers with the specified status
     */
    @Transactional(readOnly = true)
    public List<CustomerEntity> findByStatus(CustomerStatus status) {
        log.debug("Finding customers by status: {}", status);
        return customerRepository.findByStatus(status);
    }

    /**
     * Finds customers by last name, ordered by first name.
     *
     * @param lastName the last name to search for
     * @return list of matching customers
     */
    @Transactional(readOnly = true)
    public List<CustomerEntity> findByLastName(String lastName) {
        log.debug("Finding customers by last name: {}", lastName);
        return customerRepository.findByLastNameOrderByFirstNameAsc(lastName);
    }

    /**
     * Updates an existing customer.
     *
     * @param id the customer ID
     * @param customer the customer with updated data
     * @return the updated customer
     * @throws IllegalArgumentException if customer not found or email exists for another customer
     */
    @Transactional
    public CustomerEntity update(Long id, CustomerEntity customer) {
        log.debug("Updating customer with id: {}", id);

        CustomerEntity existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + id));

        // Check if email is being changed and if new email already exists
        if (!existingCustomer.email().equals(customer.email()) &&
            customerRepository.existsByEmail(customer.email())) {
            throw new IllegalArgumentException("Customer with email " + customer.email() + " already exists");
        }

        // Update fields while preserving status and audit fields
        existingCustomer
                .firstName(customer.firstName())
                .lastName(customer.lastName())
                .email(customer.email())
                .dateOfBirth(customer.dateOfBirth())
                .phoneNumber(customer.phoneNumber())
                .address(customer.address())
                .city(customer.city())
                .postalCode(customer.postalCode())
                .country(customer.country());

        CustomerEntity updatedCustomer = customerRepository.save(existingCustomer);
        log.info("Updated customer with id: {}", id);
        return updatedCustomer;
    }

    /**
     * Updates a customer's status.
     *
     * @param id the customer ID
     * @param status the new status
     * @return the updated customer
     * @throws IllegalArgumentException if customer not found
     */
    @Transactional
    public CustomerEntity updateStatus(Long id, CustomerStatus status) {
        log.debug("Updating status to {} for customer id: {}", status, id);

        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + id));

        customer.status(status);
        CustomerEntity updatedCustomer = customerRepository.save(customer);
        log.info("Updated status to {} for customer id: {}", status, id);
        return updatedCustomer;
    }

    /**
     * Deletes a customer by ID.
     *
     * @param id the customer ID
     * @throws IllegalArgumentException if customer not found
     */
    @Transactional
    public void deleteById(Long id) {
        log.debug("Deleting customer with id: {}", id);

        if (!customerRepository.existsById(id)) {
            throw new IllegalArgumentException("Customer not found with id: " + id);
        }

        customerRepository.deleteById(id);
        log.info("Deleted customer with id: {}", id);
    }
}
