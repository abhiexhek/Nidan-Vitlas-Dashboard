package com.nidan.vitals.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "observations")
@Data
public class ObservationResource {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String patientId;

    private Double weight;
    private Double height;
    private Double bmi;
    private String bmiCategory;

    private Integer systolicBP;
    private Integer diastolicBP;
    private String bpStatus;

    private String overallStatus;

    private LocalDateTime recordedAt;

    @PrePersist
    protected void onCreate() {
        recordedAt = LocalDateTime.now();
    }

}
