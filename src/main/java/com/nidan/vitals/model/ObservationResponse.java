package com.nidan.vitals.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ObservationResponse {
    private String id;
    private String patientId;
    private Double height;
    private Double weight;
    private Double bmi;
    private String bmiCategory;
    private Integer systolicBP;
    private Integer diastolicBP;
    private String bpStatus;
    private String overallStatus;
    private String statusColor;
    private LocalDateTime recordedAt;

    private Object fhirResource;
}
