package no.experis.bgo.mybank.repository;

import no.experis.bgo.mybank.model.CustomerEntity;
import no.experis.bgo.mybank.model.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long>, JpaSpecificationExecutor<CustomerEntity> {

    Optional<CustomerEntity> findByEmail(String email);

    List<CustomerEntity> findByStatus(CustomerStatus status);

    List<CustomerEntity> findByLastNameOrderByFirstNameAsc(String lastName);

    boolean existsByEmail(String email);
}
