package com.kurvalf.valvetrack.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "valves")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Valve {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String serialNo;

    @Enumerated(EnumType.STRING)
    private ValveType valveType;

    private String dn;
    private String pn;
    private String bodyMaterial;
    private String trimMaterial;
    private String sealMaterial;
    private LocalDate productionDate;
    private LocalDate testDate;
    private Double testPressure;
    private String certificateNo;
    private String apiStandard;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "facility_id")
    private Facility facility;

    private LocalDate shipmentDate;
    private LocalDate installationDate;
    private LocalDate warrantyExpiry;

    @Enumerated(EnumType.STRING)
    private ValveStatus status;

    private String qrCodePath;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "valve", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<MaintenanceLog> maintenanceLogs;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        if (status == null) status = ValveStatus.ACTIVE;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ValveType {
        BALL_VALVE("Küresel Vana"),
        PLUG_VALVE("Tıkaçlı Vana"),
        GATE_VALVE("Sürgülü Vana"),
        GLOBE_VALVE("Küçük Vana"),
        CHECK_VALVE("Çek Valf"),
        CONTROL_VALVE("Kontrol Vanası"),
        DIVERTER_VALVE("Divertör Vana"),
        BUTTERFLY_VALVE("Kelebek Vana");

        private final String label;

        ValveType(String label) { this.label = label; }

        public String getLabel() { return label; }
    }

    public enum ValveStatus {
        ACTIVE("Aktif"),
        MAINTENANCE("Bakımda"),
        WARNING("Uyarı"),
        CRITICAL("Kritik"),
        OUT_OF_SERVICE("Hizmet Dışı"),
        RETIRED("Emekli");

        private final String label;

        ValveStatus(String label) { this.label = label; }

        public String getLabel() { return label; }
    }
}
