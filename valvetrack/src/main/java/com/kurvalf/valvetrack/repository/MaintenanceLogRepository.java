package com.kurvalf.valvetrack.repository;

import com.kurvalf.valvetrack.model.MaintenanceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceLogRepository extends JpaRepository<MaintenanceLog, Long> {
    List<MaintenanceLog> findByValveIdOrderByLogDateDesc(Long valveId);

    @Query("SELECT m FROM MaintenanceLog m WHERE m.nextMaintenanceDate BETWEEN :today AND :limit ORDER BY m.nextMaintenanceDate ASC")
    List<MaintenanceLog> findUpcomingMaintenance(@org.springframework.data.repository.query.Param("today") LocalDate today,
                                                  @org.springframework.data.repository.query.Param("limit") LocalDate limit);

    @Query("SELECT m FROM MaintenanceLog m WHERE m.logDate >= :since AND m.logType = 'FAILURE' ORDER BY m.logDate DESC")
    List<MaintenanceLog> findRecentFailures(@org.springframework.data.repository.query.Param("since") LocalDate since);

    @Query("SELECT m FROM MaintenanceLog m WHERE m.status IN ('CRITICAL', 'OUT_OF_SERVICE') ORDER BY m.logDate DESC")
    List<MaintenanceLog> findCritical();
}
