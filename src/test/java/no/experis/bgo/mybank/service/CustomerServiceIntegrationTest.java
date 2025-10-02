package no.experis.bgo.mybank.service;

import lombok.extern.slf4j.Slf4j;
import no.experis.bgo.mybank.FlywayTestConfiguration;
import no.experis.bgo.mybank.TestContainersConfiguration;
import no.experis.bgo.mybank.model.CustomerEntity;
import no.experis.bgo.mybank.model.CustomerStatus;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link CustomerService}.
 * Tests service methods with real database.
 */
@Slf4j
@SpringBootTest
@Import({FlywayTestConfiguration.class, TestContainersConfiguration.class})
@Transactional
@Tag("integration-test")
@Sql("/test-data/customer-service-test-data.sql")
class CustomerServiceIntegrationTest {

    @Autowired
    private CustomerService customerService;

    @Test
    void shouldCreateCustomer() {
        CustomerEntity customer = new CustomerEntity()
                .firstName("Test")
                .lastName("User")
                .email("test.user@test.com")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .phoneNumber("+47 111 22 333")
                .address("Test Road 1")
                .city("Oslo")
                .postalCode("0123")
                .country("Norway");

        CustomerEntity result = customerService.create(customer);

        assertNotNull(result.id());
        assertEquals(CustomerStatus.ACTIVE, result.status());
        assertEquals("test.user@test.com", result.email());
    }

    @Test
    void shouldThrowExceptionWhenCreatingCustomerWithExistingEmail() {
        CustomerEntity customer = new CustomerEntity()
                .firstName("Duplicate")
                .lastName("Email")
                .email("john.doe@test.com") // Email from test data
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .phoneNumber("+47 111 22 333")
                .address("Test Road 1");

        assertThrows(IllegalArgumentException.class, () -> customerService.create(customer));
    }

    @Test
    void shouldFindCustomerById() {
        Optional<CustomerEntity> result = customerService.findById(100L);

        assertTrue(result.isPresent());
        assertEquals("John", result.get().firstName());
        assertEquals("Doe", result.get().lastName());
    }

    @Test
    void shouldFindCustomerByEmail() {
        Optional<CustomerEntity> result = customerService.findByEmail("john.doe@test.com");

        assertTrue(result.isPresent());
        assertEquals("John", result.get().firstName());
        assertEquals("Doe", result.get().lastName());
    }

    @Test
    void shouldFindAllCustomers() {
        List<CustomerEntity> results = customerService.findAll();

        assertFalse(results.isEmpty());
        assertTrue(results.size() >= 3); // At least the test data customers
    }

    @Test
    void shouldFindCustomersByStatus() {
        List<CustomerEntity> activeCustomers = customerService.findByStatus(CustomerStatus.ACTIVE);
        List<CustomerEntity> inactiveCustomers = customerService.findByStatus(CustomerStatus.INACTIVE);

        assertEquals(2, activeCustomers.size());
        assertEquals(1, inactiveCustomers.size());
    }

    @Test
    void shouldFindCustomersByLastName() {
        List<CustomerEntity> results = customerService.findByLastName("Doe");

        assertEquals(2, results.size());
        assertEquals("Jane", results.get(0).firstName()); // Should be first due to OrderByFirstNameAsc
        assertEquals("John", results.get(1).firstName());
    }

    @Test
    void shouldUpdateCustomer() {
        CustomerEntity updateData = new CustomerEntity()
                .firstName("Johnny")
                .lastName("Doe")
                .email("john.doe@test.com")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .phoneNumber("+47 999 88 777")
                .address("New Address")
                .city("New City")
                .postalCode("9999")
                .country("Norway");

        CustomerEntity result = customerService.update(100L, updateData);

        assertEquals("Johnny", result.firstName());
        assertEquals("New Address", result.address());
        assertEquals("New City", result.city());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentCustomer() {
        CustomerEntity updateData = new CustomerEntity()
                .firstName("Test")
                .lastName("User");

        assertThrows(IllegalArgumentException.class,
                () -> customerService.update(999L, updateData));
    }

    @Test
    void shouldUpdateCustomerStatus() {
        CustomerEntity result = customerService.updateStatus(100L, CustomerStatus.INACTIVE);

        assertEquals(CustomerStatus.INACTIVE, result.status());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingStatusOfNonExistentCustomer() {
        assertThrows(IllegalArgumentException.class,
                () -> customerService.updateStatus(999L, CustomerStatus.INACTIVE));
    }

    @Test
    void shouldDeleteCustomer() {
        customerService.deleteById(100L);

        Optional<CustomerEntity> result = customerService.findById(100L);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentCustomer() {
        assertThrows(IllegalArgumentException.class,
                () -> customerService.deleteById(999L));
    }
}
