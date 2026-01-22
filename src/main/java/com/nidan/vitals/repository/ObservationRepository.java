package com.nidan.vitals.repository;

import com.nidan.vitals.model.ObservationResource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ObservationRepository extends JpaRepository<ObservationResource, String> {
    List<ObservationResource> findByPatientIdContainingIgnoreCase(String patientId);
    List<ObservationResource> findByBmiCategory(String bmiCategory);
    List<ObservationResource> findByOverallStatus(String overallStatus);
}
