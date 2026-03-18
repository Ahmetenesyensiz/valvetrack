package com.kurvalf.valvetrack.repository;

import com.kurvalf.valvetrack.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByActive(boolean active);
    List<Customer> findByNameContainingIgnoreCase(String name);
}
