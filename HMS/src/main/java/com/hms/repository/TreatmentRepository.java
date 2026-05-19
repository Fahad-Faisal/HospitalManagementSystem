package com.hms.repository;

import com.hms.model.Patient;
import com.hms.model.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TreatmentRepository extends JpaRepository<Treatment, Long> {
    List<Treatment> findByPatient(Patient patient);
    List<Treatment> findByDoctorId(Long doctorId);
    List<Treatment> findByPatientId(Long patientId);
}