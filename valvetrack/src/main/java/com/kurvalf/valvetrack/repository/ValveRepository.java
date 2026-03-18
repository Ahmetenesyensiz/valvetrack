package com.kurvalf.valvetrack.repository;

import com.kurvalf.valvetrack.model.Valve;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ValveRepository extends JpaRepository<Valve, Long> {
    Optional<Valve> findBySerialNo(String serialNo);
    boolean existsBySerialNo(String serialNo);
    List<Valve> findByCustomerId(Long customerId);
    List<Valve> findByFacilityId(Long facilityId);
    List<Valve> findByStatus(Valve.ValveStatus status);

    @Query("SELECT v FROM Valve v WHERE v.warrantyExpiry BETWEEN :today AND :limit")
    List<Valve> findWarrantyExpiringSoon(@org.springframework.data.repository.query.Param("today") LocalDate today,
                                         @org.springframework.data.repository.query.Param("limit") LocalDate limit);

    @Query("SELECT COUNT(v) FROM Valve v WHERE v.status = :status")
    long countByStatus(@org.springframework.data.repository.query.Param("status") Valve.ValveStatus status);
}
