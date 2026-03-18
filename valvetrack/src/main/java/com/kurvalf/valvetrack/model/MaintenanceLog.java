package com.kurvalf.valvetrack.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "maintenance_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaintenanceLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "valve_id", nullable = false)
    private Valve valve;

    @Enumerated(EnumType.STRING)
    private LogType logType;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String partsReplaced;

    private String technicianName;
    private LocalDate logDate;
    private LocalDate nextMaintenanceDate;

    @Enumerated(EnumType.STRING)
    private LogStatus status;

    private String createdBy;
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "maintenanceLog", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<LogPhoto> photos = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        if (logDate == null) logDate = LocalDate.now();
    }

    public enum LogType {
        PERIODIC("Periyodik Bakım"),
        FAILURE("Arıza"),
        REVISION("Revizyon"),
        WARRANTY("Garanti"),
        INSTALLATION("Kurulum"),
        INSPECTION("Muayene");

        private final String label;

        LogType(String label) { this.label = label; }

        public String getLabel() { return label; }
    }

    public enum LogStatus {
        OK("Sorunsuz"),
        WARNING("Gözlemde"),
        CRITICAL("Kritik"),
        OUT_OF_SERVICE("Hizmet Dışı");

        private final String label;

        LogStatus(String label) { this.label = label; }

        public String getLabel() { return label; }
    }
}
