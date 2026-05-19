package com.hms.service;

import com.hms.model.Patient;
import com.hms.model.PatientHistory;
import com.hms.repository.PatientHistoryRepository;
import com.hms.repository.PatientRepository;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PatientHistoryRepository patientHistoryRepository;

    // Create new patient
    public Patient createPatient(Patient patient) {
        // Generate unique patient ID
        String patientId = "PAT" + System.currentTimeMillis();
        patient.setPatientId(patientId);

        // Set default password if not provided
        if (patient.getPassword() == null || patient.getPassword().isEmpty()) {
            patient.setPassword(patient.getPhone());
        }

        return patientRepository.save(patient);
    }

    // Update patient information
    public Patient updatePatient(Long id, Patient updatedPatient) {
        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        existingPatient.setName(updatedPatient.getName());
        existingPatient.setEmail(updatedPatient.getEmail());
        existingPatient.setPhone(updatedPatient.getPhone());
        existingPatient.setAddress(updatedPatient.getAddress());
        existingPatient.setDateOfBirth(updatedPatient.getDateOfBirth());
        existingPatient.setGender(updatedPatient.getGender());
        existingPatient.setBloodGroup(updatedPatient.getBloodGroup());

        return patientRepository.save(existingPatient);
    }

    // Delete patient
    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }

    // Get patient by ID
    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }

    // Get patient by patient ID
    public Optional<Patient> getPatientByPatientId(String patientId) {
        return patientRepository.findByPatientId(patientId);
    }

    // Get all patients
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    // Search patients by name
    public List<Patient> searchPatientsByName(String name) {
        return patientRepository.findByNameContainingIgnoreCase(name);
    }

    // Change patient password
    public void changePassword(Long id, String oldPassword, String newPassword) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        if (!patient.getPassword().equals(oldPassword)) {
            throw new RuntimeException("Old password is incorrect");
        }

        patient.setPassword(newPassword);
        patientRepository.save(patient);
    }

    // Add medical history entry
    public PatientHistory addMedicalHistory(Long patientId, String diagnosis, String treatment, String notes) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        PatientHistory history = new PatientHistory();
        history.setPatient(patient);
        history.setDiagnosis(diagnosis);
        history.setTreatment(treatment);
        history.setNotes(notes);
        history.setRecordDate(LocalDateTime.now());

        return patientHistoryRepository.save(history);
    }

    // Get patient medical history
    public List<PatientHistory> getMedicalHistory(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return patientHistoryRepository.findByPatientOrderByRecordDateDesc(patient);
    }

    // Validate patient credentials for login
    public Optional<Patient> login(String patientId, String password) {
        Optional<Patient> patient = patientRepository.findByPatientId(patientId);
        if (patient.isPresent() && patient.get().getPassword().equals(password)) {
            return patient;
        }
        return Optional.empty();
    }

    // Get patient count
    public long getPatientCount() {
        return patientRepository.count();
    }

    // Get recent patients
    public List<Patient> getRecentPatients(int limit) {
        return patientRepository.findAll().stream()
                .limit(limit)
                .toList();
    }
}