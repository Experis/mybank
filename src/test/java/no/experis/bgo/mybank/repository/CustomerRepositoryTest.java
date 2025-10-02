package no.experis.bgo.mybank.repository;

import lombok.extern.slf4j.Slf4j;
import no.experis.bgo.mybank.model.CustomerEntity;
import no.experis.bgo.mybank.model.CustomerStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
class CustomerRepositoryTest extends AbstractRepositoryTest {

    @Autowired
    private CustomerRepository repository;

    @Test
    @Sql("classpath:test-data/customer-test-data.sql")
    void shouldFindCustomerByEmail() {
        // When
        Optional<CustomerEntity> result = repository.findByEmail("john.doe@example.com");

        // Then
        assertTrue(result.isPresent());
        assertEquals("John", result.get().firstName());
        assertEquals("Doe", result.get().lastName());
    }

    @Test
    @Sql("classpath:test-data/customer-test-data.sql")
    void shouldFindCustomersByStatus() {
        // When
        List<CustomerEntity> activeCustomers = repository.findByStatus(CustomerStatus.ACTIVE);

        // Then
        assertFalse(activeCustomers.isEmpty());
        activeCustomers.forEach(customer ->
            assertEquals(CustomerStatus.ACTIVE, customer.status())
        );
    }

    @Test
    void shouldSaveNewCustomer() {
        // Given
        CustomerEntity customer = new CustomerEntity()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .dateOfBirth(LocalDate.of(1990, 1, 15))
                .phoneNumber("+47 123 45 678")
                .address("Street 123")
                .city("Oslo")
                .postalCode("0123")
                .country("Norway")
                .status(CustomerStatus.ACTIVE);

        // When
        CustomerEntity saved = repository.saveAndFlush(customer);

        // Then
        assertNotNull(saved.id());
        assertEquals("Jane", saved.firstName());
        assertEquals("Smith", saved.lastName());
        assertNotNull(saved.created());
        assertNotNull(saved.updated());
    }

    @Test
    @Sql("classpath:test-data/customer-test-data.sql")
    void shouldFindCustomersByLastName() {
        // When
        List<CustomerEntity> customers = repository.findByLastNameOrderByFirstNameAsc("Doe");

        // Then
        assertFalse(customers.isEmpty());
        customers.forEach(customer -> assertEquals("Doe", customer.lastName()));
    }
}
