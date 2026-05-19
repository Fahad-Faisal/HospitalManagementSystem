package com.hms.service;

import com.hms.model.Appointment;
import com.hms.model.Doctor;
import com.hms.model.Prescription;
import com.hms.model.Treatment;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PrescriptionRepository;
import com.hms.repository.TreatmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TreatmentService {

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    // Create new treatment for an appointment
    public Treatment createTreatment(Long appointmentId, Long doctorId, String diagnosis,
                                     String symptoms, String treatmentPlan, String notes) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Check if treatment already exists
        if (appointment.getTreatment() != null) {
            throw new RuntimeException("Treatment already exists for this appointment");
        }

        Treatment treatment = new Treatment();
        treatment.setAppointment(appointment);
        treatment.setDoctor(doctor);
        treatment.setPatient(appointment.getPatient());
        treatment.setDiagnosis(diagnosis);
        treatment.setSymptoms(symptoms);
        treatment.setTreatmentPlan(treatmentPlan);
        treatment.setNotes(notes);
        treatment.setTreatmentDate(LocalDateTime.now());

        // Update appointment status
        appointment.setStatus("COMPLETED");
        appointmentRepository.save(appointment);

        return treatmentRepository.save(treatment);
    }

    // Update treatment
    public Treatment updateTreatment(Long treatmentId, String diagnosis, String symptoms,
                                     String treatmentPlan, String notes) {
        Treatment treatment = treatmentRepository.findById(treatmentId)
                .orElseThrow(() -> new RuntimeException("Treatment not found"));

        treatment.setDiagnosis(diagnosis);
        treatment.setSymptoms(symptoms);
        treatment.setTreatmentPlan(treatmentPlan);
        treatment.setNotes(notes);

        return treatmentRepository.save(treatment);
    }

    // Add prescription to treatment
    public Prescription addPrescription(Long treatmentId, String medicineName, String dosage,
                                        String frequency, Integer duration, String instructions) {
        Treatment treatment = treatmentRepository.findById(treatmentId)
                .orElseThrow(() -> new RuntimeException("Treatment not found"));

        Prescription prescription = new Prescription();
        prescription.setTreatment(treatment);
        prescription.setMedicineName(medicineName);
        prescription.setDosage(dosage);
        prescription.setFrequency(frequency);
        prescription.setDuration(duration);
        prescription.setInstructions(instructions);

        return prescriptionRepository.save(prescription);
    }

    // Update prescription
    public Prescription updatePrescription(Long prescriptionId, String medicineName, String dosage,
                                           String frequency, Integer duration, String instructions) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found"));

        prescription.setMedicineName(medicineName);
        prescription.setDosage(dosage);
        prescription.setFrequency(frequency);
        prescription.setDuration(duration);
        prescription.setInstructions(instructions);

        return prescriptionRepository.save(prescription);
    }

    // Delete prescription
    public void deletePrescription(Long prescriptionId) {
        prescriptionRepository.deleteById(prescriptionId);
    }

    // Get treatment by ID
    public Treatment getTreatmentById(Long id) {
        return treatmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Treatment not found"));
    }

    // Get all treatments for a patient
    public List<Treatment> getTreatmentsByPatient(Long patientId) {
        return treatmentRepository.findByPatientId(patientId);
    }

    // Get all treatments for a doctor
    public List<Treatment> getTreatmentsByDoctor(Long doctorId) {
        return treatmentRepository.findByDoctorId(doctorId);
    }

    // Get prescriptions for a treatment
    public List<Prescription> getPrescriptionsForTreatment(Long treatmentId) {
        Treatment treatment = treatmentRepository.findById(treatmentId)
                .orElseThrow(() -> new RuntimeException("Treatment not found"));
        return prescriptionRepository.findByTreatment(treatment);
    }

    // Get treatment statistics
    public Map<String, Object> getTreatmentStatistics() {
        Map<String, Object> stats = new HashMap<>();

        List<Treatment> allTreatments = treatmentRepository.findAll();

        stats.put("totalTreatments", allTreatments.size());
        stats.put("totalPrescriptions", prescriptionRepository.count());

        // Most common diagnoses
        Map<String, Long> diagnosisCount = new HashMap<>();
        for (Treatment treatment : allTreatments) {
            diagnosisCount.merge(treatment.getDiagnosis(), 1L, Long::sum);
        }
        stats.put("commonDiagnoses", diagnosisCount);

        // Treatments by month
        Map<String, Long> treatmentsByMonth = new HashMap<>();
        for (Treatment treatment : allTreatments) {
            String month = treatment.getTreatmentDate().getMonth().toString();
            treatmentsByMonth.merge(month, 1L, Long::sum);
        }
        stats.put("treatmentsByMonth", treatmentsByMonth);

        return stats;
    }
}