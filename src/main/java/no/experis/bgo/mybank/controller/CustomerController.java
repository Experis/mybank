package no.experis.bgo.mybank.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import no.experis.bgo.mybank.api.CustomersApi;
import no.experis.bgo.mybank.api.model.Customer;
import no.experis.bgo.mybank.api.model.CustomerRequest;
import no.experis.bgo.mybank.api.model.CustomerStatus;
import no.experis.bgo.mybank.mapper.CustomerMapper;
import no.experis.bgo.mybank.model.CustomerEntity;
import no.experis.bgo.mybank.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for Customer API.
 * Implements the generated OpenAPI interface.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class CustomerController implements CustomersApi {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    @Override
    public ResponseEntity<Customer> createCustomer(CustomerRequest customerRequest) {
        log.trace("Creating customer: {}", customerRequest);

        try {
            CustomerEntity entity = customerMapper.toEntity(customerRequest);
            CustomerEntity savedEntity = customerService.create(entity);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(customerMapper.toApiModel(savedEntity));
        } catch (IllegalArgumentException e) {
            log.error("Failed to create customer", e);
            throw e;
        }
    }

    @Override
    public ResponseEntity<Void> deleteCustomer(Long id) {
        log.trace("Deleting customer with id: {}", id);

        try {
            customerService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Failed to delete customer", e);
            return ResponseEntity.notFound().build();
        }
    }

    @Override
    public ResponseEntity<Customer> getCustomerByEmail(String email) {
        log.trace("Finding customer by email: {}", email);

        return customerService.findByEmail(email)
                .map(customerMapper::toApiModel)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Customer> getCustomerById(Long id) {
        log.trace("Finding customer by id: {}", id);

        return customerService.findById(id)
                .map(customerMapper::toApiModel)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Customer>> getCustomers(CustomerStatus status) {
        log.trace("Getting customers with status: {}", status);

        List<CustomerEntity> customers;
        if (status != null) {
            customers = customerService.findByStatus(no.experis.bgo.mybank.model.CustomerStatus.valueOf(status.name()));
        } else {
            customers = customerService.findAll();
        }

        return ResponseEntity.ok(customerMapper.toApiModelList(customers));
    }

    @Override
    public ResponseEntity<List<Customer>> searchCustomersByLastName(String lastName) {
        log.trace("Searching customers by last name: {}", lastName);

        List<CustomerEntity> customers = customerService.findByLastName(lastName);
        return ResponseEntity.ok(customerMapper.toApiModelList(customers));
    }
}
