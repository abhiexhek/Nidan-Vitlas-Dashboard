package com.nidan.vitals.controller;

import com.nidan.vitals.model.*;
import com.nidan.vitals.service.ObservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ObservationController {

    @Autowired
    private ObservationService observationService;

    @PostMapping("/fhir/observation")
    public ResponseEntity<?> createObservation(@Valid @RequestBody ObservationRequest request) {
        try {
            System.out.println("Received observation request: " + request);
            ObservationResponse response = observationService.createObservation(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create observation: " + e.getMessage()));
        }
    }

    @GetMapping("/fhir/observation")
    public ResponseEntity<?> getObservations(
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false, defaultValue = "all") String filter) {
        try {
            System.out.println("Fetching observations - patientId: " + patientId + ", filter: " + filter);
            List<ObservationResponse> observations = observationService.getAllObservations(patientId, filter);

            Map<String, Object> response = new HashMap<>();
            response.put("count", observations.size());
            response.put("observations", observations);

            if (observations.isEmpty()) {
                response.put("message", "No patient found");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to retrieve observations: " + e.getMessage()));
        }
    }

    @PostMapping("/calculate/bmi")
    public ResponseEntity<?> calculateBMI(@RequestBody Map<String, Object> request) {
        try {
            System.out.println("BMI calculation request: " + request);

            Double height = null;
            Double weight = null;

            if (request.get("height") != null) {
                height = Double.parseDouble(request.get("height").toString());
            }
            if (request.get("weight") != null) {
                weight = Double.parseDouble(request.get("weight").toString());
            }

            if (height == null || weight == null || height <= 0 || weight <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Height and weight must be positive numbers"));
            }

            Double bmi = weight / Math.pow(height / 100, 2);
            bmi = Math.round(bmi * 10.0) / 10.0;

            String category;
            String color;

            if (bmi < 18.5) {
                category = "Underweight";
                color = "#17a2b8"; // Blue
            } else if (bmi < 25) {
                category = "Normal";
                color = "#28a745"; // Green
            } else if (bmi < 30) {
                category = "Overweight";
                color = "#ffc107"; // Yellow
            } else {
                category = "Obese";
                color = "#dc3545"; // Red
            }

            Map<String, Object> response = new HashMap<>();
            response.put("bmi", bmi);
            response.put("category", category);
            response.put("color", color);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid input: " + e.getMessage()));
        }
    }

    @GetMapping("/test")
    public ResponseEntity<?> testEndpoint() {
        return ResponseEntity.ok(Map.of(
                "message", "Nidan Vitals API is running",
                "timestamp", new Date(),
                "endpoints", List.of(
                        "POST /api/fhir/observation",
                        "GET /api/fhir/observation",
                        "POST /api/calculate/bmi"
                )
        ));
    }

    @GetMapping("/fhir/observation/{id}")
    public ResponseEntity<?> getObservationById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(Map.of(
                    "message", "Observation details endpoint",
                    "id", id,
                    "note", "Implement repository method to fetch by ID"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Observation not found with id: " + id));
        }
    }
}