package com.kurvalf.valvetrack.service;

import com.kurvalf.valvetrack.model.*;
import com.kurvalf.valvetrack.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValveService {

    private final ValveRepository valveRepository;
    private final MaintenanceLogRepository maintenanceLogRepository;
    private final LogPhotoRepository logPhotoRepository;
    private final CustomerRepository customerRepository;
    private final FacilityRepository facilityRepository;

    private static final String UPLOAD_DIR = "uploads/photos/";

    // ===== VALVE =====
    public List<Valve> getAllValves() {
        return valveRepository.findAll();
    }

    public Optional<Valve> findById(Long id) {
        return valveRepository.findById(id);
    }

    public Optional<Valve> findBySerialNo(String serialNo) {
        return valveRepository.findBySerialNo(serialNo);
    }

    public Valve saveValve(Valve valve) {
        if (valve.getSerialNo() == null || valve.getSerialNo().isBlank()) {
            valve.setSerialNo(generateSerialNo(valve.getValveType()));
        }
        return valveRepository.save(valve);
    }

    public void deleteValve(Long id) {
        valveRepository.deleteById(id);
    }

    private String generateSerialNo(Valve.ValveType type) {
        String prefix = type != null ? type.name().substring(0, 2).toUpperCase() : "VL";
        String year = String.valueOf(LocalDate.now().getYear()).substring(2);
        String rand = String.format("%05d", new Random().nextInt(99999));
        return prefix + "-" + year + "-" + rand;
    }

    // ===== DASHBOARD =====
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalValves", valveRepository.count());
        stats.put("activeValves", valveRepository.countByStatus(Valve.ValveStatus.ACTIVE));
        stats.put("criticalValves", valveRepository.countByStatus(Valve.ValveStatus.CRITICAL));
        stats.put("maintenanceValves", valveRepository.countByStatus(Valve.ValveStatus.MAINTENANCE));

        LocalDate today = LocalDate.now();
        List<MaintenanceLog> recentFailures = maintenanceLogRepository.findRecentFailures(today.minusDays(30));
        recentFailures.forEach(log -> {
            if (log.getValve() != null) {
                log.getValve().getSerialNo(); // Initialize valve
            }
        });
        stats.put("recentFailures", recentFailures);
        stats.put("upcomingMaintenance", maintenanceLogRepository.findUpcomingMaintenance(today, today.plusDays(30)));
        stats.put("criticalLogs", maintenanceLogRepository.findCritical());
        stats.put("warrantyExpiring", valveRepository.findWarrantyExpiringSoon(today, today.plusDays(30)));
        stats.put("totalCustomers", customerRepository.count());

        return stats;
    }

    // ===== MAINTENANCE LOG =====
    public MaintenanceLog saveLog(MaintenanceLog log, List<MultipartFile> photos) {
        MaintenanceLog saved = maintenanceLogRepository.save(log);

        // Vana durumunu güncelle
        if (saved.getValve() != null && log.getStatus() != null) {
            Valve valve = saved.getValve();
            switch (log.getStatus()) {
                case CRITICAL -> valve.setStatus(Valve.ValveStatus.CRITICAL);
                case OUT_OF_SERVICE -> valve.setStatus(Valve.ValveStatus.OUT_OF_SERVICE);
                case WARNING -> valve.setStatus(Valve.ValveStatus.WARNING);
                case OK -> valve.setStatus(Valve.ValveStatus.ACTIVE);
            }
            valveRepository.save(valve);
        }

        // Fotoğrafları kaydet
        if (photos != null) {
            for (MultipartFile photo : photos) {
                if (!photo.isEmpty()) {
                    try {
                        String filePath = savePhoto(photo);
                        
                        LogPhoto logPhoto = new LogPhoto();
                        logPhoto.setMaintenanceLog(saved);
                        logPhoto.setFilePath(filePath);
                        logPhotoRepository.save(logPhoto);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        return saved;
    }

    public List<MaintenanceLog> getLogsByValve(Long valveId) {
        return maintenanceLogRepository.findByValveIdOrderByLogDateDesc(valveId);
    }

    public Optional<MaintenanceLog> findLogById(Long id) {
        return maintenanceLogRepository.findById(id);
    }

    public List<LogPhoto> getPhotosByLog(Long logId) {
        return logPhotoRepository.findByMaintenanceLogId(logId);
    }

    public void addPhotosToLog(Long logId, List<MultipartFile> photos) {
        MaintenanceLog log = maintenanceLogRepository.findById(logId)
            .orElseThrow(() -> new RuntimeException("Log bulunamadı"));

        if (photos != null) {
            for (MultipartFile photo : photos) {
                if (!photo.isEmpty()) {
                    try {
                        String filePath = savePhoto(photo);
                        
                        LogPhoto logPhoto = new LogPhoto();
                        logPhoto.setMaintenanceLog(log);
                        logPhoto.setFilePath(filePath);
                        logPhotoRepository.save(logPhoto);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // ===== CUSTOMER & FACILITY =====
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public Optional<Customer> findCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public List<Facility> getFacilitiesByCustomer(Long customerId) {
        return facilityRepository.findByCustomerId(customerId);
    }

    public Facility saveFacility(Facility facility) {
        return facilityRepository.save(facility);
    }

    public List<Facility> getAllFacilities() {
        return facilityRepository.findAll();
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    public List<Valve> getValvesByCustomer(Long customerId) {
        // Hem direkt müşteriye bağlı hem de müşterinin tesislerine bağlı vanaları getir
        List<Valve> valves = new ArrayList<>();
        
        // Direkt müşteriye bağlı vanalar
        List<Valve> directValves = valveRepository.findByCustomerId(customerId);
        valves.addAll(directValves);
        
        // Müşterinin tesislerine bağlı vanalar
        List<Facility> facilities = facilityRepository.findByCustomerId(customerId);
        for (Facility facility : facilities) {
            List<Valve> facilityValves = valveRepository.findByFacilityId(facility.getId());
            valves.addAll(facilityValves);
        }
        
        return valves;
    }

    // ===== HELPER METHODS =====
    private String savePhoto(MultipartFile photo) throws Exception {
        String uploadDir = System.getProperty("user.dir") + "/uploads/photos/";
        java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDir);
        if (!java.nio.file.Files.exists(uploadPath)) {
            java.nio.file.Files.createDirectories(uploadPath);
        }

        // Türkçe karakter ve boşlukları temizle
        String originalName = photo.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
        String filename = System.currentTimeMillis() + "_" + originalName;
        java.nio.file.Path filePath = uploadPath.resolve(filename);
        java.nio.file.Files.copy(photo.getInputStream(), filePath,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        return "uploads/photos/" + filename;
    }
}
