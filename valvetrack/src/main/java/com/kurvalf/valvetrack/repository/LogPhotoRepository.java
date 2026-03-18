package com.kurvalf.valvetrack.repository;

import com.kurvalf.valvetrack.model.LogPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogPhotoRepository extends JpaRepository<LogPhoto, Long> {
    List<LogPhoto> findByMaintenanceLogId(Long logId);
}
