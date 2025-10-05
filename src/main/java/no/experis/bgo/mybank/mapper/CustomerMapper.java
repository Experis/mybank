package no.experis.bgo.mybank.mapper;

import lombok.extern.slf4j.Slf4j;
import no.experis.bgo.mybank.api.model.Customer;
import no.experis.bgo.mybank.api.model.CustomerRequest;
import no.experis.bgo.mybank.api.model.CustomerStatus;
import no.experis.bgo.mybank.model.CustomerEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for converting between Customer (API layer) and CustomerEntity (domain layer).
 */
@Slf4j
@Component
public class CustomerMapper {

    private OffsetDateTime toOffsetDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.atOffset(ZoneOffset.UTC) : null;
    }

    /**
     * Converts a domain entity to an API model.
     */
    public Customer toApiModel(CustomerEntity entity) {
        if (entity == null) {
            return null;
        }

        Customer customer = new Customer();
        customer.id(entity.id());
        customer.email(entity.email());
        customer.firstName(entity.firstName());
        customer.lastName(entity.lastName());
        customer.dateOfBirth(entity.dateOfBirth());
        customer.phoneNumber(entity.phoneNumber());
        customer.address(entity.address());
        customer.city(entity.city());
        customer.postalCode(entity.postalCode());
        customer.country(entity.country());
        customer.status(CustomerStatus.valueOf(entity.status().name()));
        customer.created(toOffsetDateTime(entity.created()));
        customer.updated(toOffsetDateTime(entity.updated()));

        return customer;
    }

    /**
     * Converts a CustomerRequest to a CustomerEntity.
     */
    public CustomerEntity toEntity(CustomerRequest request) {
        if (request == null) {
            return null;
        }

        return new CustomerEntity()
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .dateOfBirth(LocalDate.parse(request.getDateOfBirth().toString()))
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .city(request.getCity())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .status(no.experis.bgo.mybank.model.CustomerStatus.ACTIVE);
    }

    /**
     * Converts a list of customer entities to a list of API models.
     */
    public List<Customer> toApiModelList(List<CustomerEntity> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
                .map(this::toApiModel)
                .collect(Collectors.toList());
    }
}
