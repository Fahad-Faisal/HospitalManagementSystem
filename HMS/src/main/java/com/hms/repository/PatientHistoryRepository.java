package com.hms.repository;


import com.hms.model.Patient;
import com.hms.model.PatientHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PatientHistoryRepository extends JpaRepository<PatientHistory, Long> {
    List<PatientHistory> findByPatient(Patient patient);
    List<PatientHistory> findByPatientOrderByRecordDateDesc(Patient patient);
}