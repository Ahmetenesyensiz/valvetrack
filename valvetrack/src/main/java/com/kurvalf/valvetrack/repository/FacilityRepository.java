package com.kurvalf.valvetrack.repository;

import com.kurvalf.valvetrack.model.Facility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacilityRepository extends JpaRepository<Facility, Long> {
    List<Facility> findByCustomerId(Long customerId);
}
