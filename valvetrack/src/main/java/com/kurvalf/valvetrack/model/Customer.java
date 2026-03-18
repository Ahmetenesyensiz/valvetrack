package com.kurvalf.valvetrack.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String sector;
    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String country;
    private boolean active;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Facility> facilities;

    @PrePersist
    public void prePersist() {
        active = true;
    }
}
