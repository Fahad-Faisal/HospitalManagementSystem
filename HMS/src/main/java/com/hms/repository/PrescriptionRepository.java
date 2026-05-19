package com.hms.repository;

import com.hms.model.Prescription;
import com.hms.model.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByTreatment(Treatment treatment);
    List<Prescription> findByTreatmentId(Long treatmentId);
    List<Prescription> findByPatientId(Long patientId);
    List<Prescription> findByDoctorId(Long doctorId);
    List<Prescription> findByStatus(String status);

    @Query("SELECT p FROM Prescription p WHERE p.prescriptionNumber = :prescriptionNumber")
    Prescription findByPrescriptionNumber(@Param("prescriptionNumber") String prescriptionNumber);

    @Query("SELECT p FROM Prescription p WHERE p.patient.id = :patientId AND p.status = 'ACTIVE'")
    List<Prescription> findActivePrescriptionsByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT COUNT(p) FROM Prescription p WHERE p.doctor.id = :doctorId")
    Long countByDoctorId(@Param("doctorId") Long doctorId);
}