package com.nidan.vitals.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ObservationRequest {
    @NotBlank(message = "Patient ID is required")
    @JsonProperty("patientId")
    private String patientId;

    @NotNull(message = "Height is required")
    @Positive(message = "Height must be positive")
    @JsonProperty("height")
    private Double height;

    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    @JsonProperty("weight")
    private Double weight;

    @NotNull(message = "Systolic BP is required")
    @Min(value = 50, message = "Systolic BP must be at least 50")
    @Max(value = 250, message = "Systolic BP cannot exceed 250")
    @JsonProperty("systolicBP")
    private Integer systolicBP;

    @NotNull(message = "Diastolic BP is required")
    @Min(value = 30, message = "Diastolic BP must be at least 30")
    @Max(value = 150, message = "Diastolic BP cannot exceed 150")
    @JsonProperty("diastolicBP")
    private Integer diastolicBP;
}
