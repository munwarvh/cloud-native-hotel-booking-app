package com.vs.customer.repository;

import com.vs.customer.model.Customer;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

@Profile("local")  // Only use this repository in local profile
public interface CustomerJpaRepository extends JpaRepository<Customer, String> {

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);
}
