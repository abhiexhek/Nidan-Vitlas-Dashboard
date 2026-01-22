package com.nidan.vitals.service;

import com.nidan.vitals.model.*;
import com.nidan.vitals.repository.ObservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.hl7.fhir.r4.model.*;
import org.hl7.fhir.r4.model.Observation.ObservationComponentComponent;
import ca.uhn.fhir.context.FhirContext;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ObservationService {

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private BMICalculatorService bmiCalculator;

    private final FhirContext fhirContext = FhirContext.forR4();

    public ObservationResponse createObservation(ObservationRequest request) {
        // Calculate BMI and categories
        double bmi = bmiCalculator.calculateBMI(request.getWeight(), request.getHeight());
        String bmiCategory = bmiCalculator.getBMICategory(bmi);
        String bpStatus = bmiCalculator.getBPStatus(request.getSystolicBP(), request.getDiastolicBP());
        String overallStatus = bmiCalculator.getOverallStatus(bmiCategory, bpStatus);
        String statusColor = bmiCalculator.getStatusColor(overallStatus);

        // Create entity
        ObservationResource observation = new ObservationResource();
        observation.setPatientId(request.getPatientId());
        observation.setHeight(request.getHeight());
        observation.setWeight(request.getWeight());
        observation.setBmi(Math.round(bmi * 10.0) / 10.0); // Round to 1 decimal
        observation.setBmiCategory(bmiCategory);
        observation.setSystolicBP(request.getSystolicBP());
        observation.setDiastolicBP(request.getDiastolicBP());
        observation.setBpStatus(bpStatus);
        observation.setOverallStatus(overallStatus);

        // Save to database
        ObservationResource saved = observationRepository.save(observation);

        // Create FHIR resource
        org.hl7.fhir.r4.model.Observation fhirObservation = createFHIRObservation(saved);
        String fhirJson = fhirContext.newJsonParser().encodeResourceToString(fhirObservation);

        // Prepare response
        ObservationResponse response = new ObservationResponse();
        response.setId(saved.getId());
        response.setPatientId(saved.getPatientId());
        response.setHeight(saved.getHeight());
        response.setWeight(saved.getWeight());
        response.setBmi(saved.getBmi());
        response.setBmiCategory(saved.getBmiCategory());
        response.setSystolicBP(saved.getSystolicBP());
        response.setDiastolicBP(saved.getDiastolicBP());
        response.setBpStatus(saved.getBpStatus());
        response.setOverallStatus(saved.getOverallStatus());
        response.setStatusColor(statusColor);
        response.setRecordedAt(saved.getRecordedAt());
        response.setFhirResource(fhirJson);

        return response;
    }

    public List<ObservationResponse> getAllObservations(String patientId, String filter) {
        List<ObservationResource> observations;

        if (patientId != null && !patientId.trim().isEmpty()) {
            observations = observationRepository.findByPatientIdContainingIgnoreCase(patientId);
        } else {
            observations = observationRepository.findAll();
        }

        // Apply filter
        if (filter != null && !filter.equalsIgnoreCase("all")) {
            observations = observations.stream()
                    .filter(obs -> {
                        switch (filter.toLowerCase()) {
                            case "normal":
                                return obs.getOverallStatus().equalsIgnoreCase("Normal");
                            case "overweight":
                                return obs.getBmiCategory().equalsIgnoreCase("Overweight");
                            case "obese":
                                return obs.getBmiCategory().equalsIgnoreCase("Obese");
                            case "high risk":
                                return obs.getOverallStatus().equalsIgnoreCase("High Risk");
                            default:
                                return true;
                        }
                    })
                    .collect(Collectors.toList());
        }

        return observations.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ObservationResponse mapToResponse(ObservationResource observation) {
        String statusColor = bmiCalculator.getStatusColor(observation.getOverallStatus());

        ObservationResponse response = new ObservationResponse();
        response.setId(observation.getId());
        response.setPatientId(observation.getPatientId());
        response.setHeight(observation.getHeight());
        response.setWeight(observation.getWeight());
        response.setBmi(observation.getBmi());
        response.setBmiCategory(observation.getBmiCategory());
        response.setSystolicBP(observation.getSystolicBP());
        response.setDiastolicBP(observation.getDiastolicBP());
        response.setBpStatus(observation.getBpStatus());
        response.setOverallStatus(observation.getOverallStatus());
        response.setStatusColor(statusColor);
        response.setRecordedAt(observation.getRecordedAt());

        return response;
    }

    private org.hl7.fhir.r4.model.Observation createFHIRObservation(ObservationResource obs) {
        org.hl7.fhir.r4.model.Observation fhirObs = new org.hl7.fhir.r4.model.Observation();

        // Set resource type and status
        fhirObs.setId(obs.getId());
        fhirObs.setStatus(org.hl7.fhir.r4.model.Observation.ObservationStatus.FINAL);

        // Set category
        CodeableConcept category = new CodeableConcept();
        Coding categoryCoding = new Coding()
                .setSystem("http://terminology.hl7.org/CodeSystem/observation-category")
                .setCode("vital-signs")
                .setDisplay("Vital Signs");
        category.addCoding(categoryCoding);
        fhirObs.addCategory(category);

        // Set code (LOINC 85353-1)
        CodeableConcept code = new CodeableConcept();
        Coding codeCoding = new Coding()
                .setSystem("http://loinc.org")
                .setCode("85353-1")
                .setDisplay("Vital signs, weight, height, and BMI panel");
        code.addCoding(codeCoding);
        code.setText("Vital Signs Panel");
        fhirObs.setCode(code);

        // Set subject
        fhirObs.setSubject(new Reference("Patient/" + obs.getPatientId()));

        // Set effective date time
        fhirObs.setEffective(new DateTimeType(obs.getRecordedAt().toString()));

        // Add components
        addComponent(fhirObs, "8302-2", "Body height", obs.getHeight(), "cm", "http://unitsofmeasure.org", "cm");
        addComponent(fhirObs, "29463-7", "Body weight", obs.getWeight(), "kg", "http://unitsofmeasure.org", "kg");
        addComponent(fhirObs, "39156-5", "Body mass index", obs.getBmi(), "kg/m2", "http://unitsofmeasure.org", "kg/m2");
        addComponent(fhirObs, "8480-6", "Systolic blood pressure", obs.getSystolicBP().doubleValue(), "mmHg", "http://unitsofmeasure.org", "mm[Hg]");
        addComponent(fhirObs, "8462-4", "Diastolic blood pressure", obs.getDiastolicBP().doubleValue(), "mmHg", "http://unitsofmeasure.org", "mm[Hg]");

        return fhirObs;
    }

    private void addComponent(org.hl7.fhir.r4.model.Observation observation,
                              String loincCode, String display,
                              Double value, String unit, String system, String code) {
        ObservationComponentComponent component = new ObservationComponentComponent();

        CodeableConcept componentCode = new CodeableConcept();
        Coding coding = new Coding()
                .setSystem("http://loinc.org")
                .setCode(loincCode)
                .setDisplay(display);
        componentCode.addCoding(coding);
        component.setCode(componentCode);

        Quantity quantity = new Quantity()
                .setValue(value)
                .setUnit(unit)
                .setSystem(system)
                .setCode(code);
        component.setValue(quantity);

        observation.addComponent(component);
    }
}