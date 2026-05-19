package com.hms.service;

import com.hms.model.Doctor;
import com.hms.model.DoctorAvailability;
import com.hms.repository.DoctorAvailabilityRepository;
import com.hms.repository.DoctorRepository;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DoctorAvailabilityRepository availabilityRepository;

    // Create new doctor (Admin only)
    public Doctor createDoctor(Doctor doctor) {
        String doctorId = "DOC" + System.currentTimeMillis();
        doctor.setDoctorId(doctorId);

        if (doctor.getPassword() == null || doctor.getPassword().isEmpty()) {
            doctor.setPassword("doctor123");
        }

        return doctorRepository.save(doctor);
    }

    // Update doctor information
    public Doctor updateDoctor(Long id, Doctor updatedDoctor) {
        Doctor existingDoctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        existingDoctor.setName(updatedDoctor.getName());
        existingDoctor.setEmail(updatedDoctor.getEmail());
        existingDoctor.setPhone(updatedDoctor.getPhone());
        existingDoctor.setSpecialization(updatedDoctor.getSpecialization());
        existingDoctor.setQualification(updatedDoctor.getQualification());
        existingDoctor.setExperience(updatedDoctor.getExperience());

        return doctorRepository.save(existingDoctor);
    }

    // Delete doctor
    public void deleteDoctor(Long id) {
        doctorRepository.deleteById(id);
    }

    // Get doctor by ID
    public Optional<Doctor> getDoctorById(Long id) {
        return doctorRepository.findById(id);
    }

    // Get doctor by doctor ID
    public Optional<Doctor> getDoctorByDoctorId(String doctorId) {
        return doctorRepository.findByDoctorId(doctorId);
    }

    // Get all doctors
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    // Get doctors by specialization
    public List<Doctor> getDoctorsBySpecialization(String specialization) {
        return doctorRepository.findBySpecialization(specialization);
    }

    // Add availability slot
    public DoctorAvailability addAvailabilitySlot(Long doctorId, String dayOfWeek,
                                                  LocalDateTime startTime, LocalDateTime endTime) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        DoctorAvailability availability = new DoctorAvailability();
        availability.setDoctor(doctor);
        availability.setDayOfWeek(dayOfWeek);
        availability.setStartTime(startTime);
        availability.setEndTime(endTime);
        availability.setIsAvailable(true);

        return availabilityRepository.save(availability);
    }

    // Remove availability slot
    public void removeAvailabilitySlot(Long slotId) {
        availabilityRepository.deleteById(slotId);
    }

    // Get doctor availability
    public List<DoctorAvailability> getDoctorAvailability(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return availabilityRepository.findByDoctor(doctor);
    }

    // Get available doctors for a specific time
    public List<Doctor> getAvailableDoctors(LocalDateTime dateTime) {
        return doctorRepository.findAll().stream()
                .filter(doctor -> isDoctorAvailable(doctor.getId(), dateTime))
                .toList();
    }

    // Check if doctor is available at given time
    public boolean isDoctorAvailable(Long doctorId, LocalDateTime dateTime) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return false;

        String dayOfWeek = dateTime.getDayOfWeek().toString();
        return availabilityRepository.findByDoctor(doctor).stream()
                .anyMatch(slot -> slot.getIsAvailable() &&
                        slot.getDayOfWeek().equalsIgnoreCase(dayOfWeek) &&
                        !dateTime.toLocalTime().isBefore(slot.getStartTime().toLocalTime()) &&
                        !dateTime.toLocalTime().isAfter(slot.getEndTime().toLocalTime()));
    }

    // Validate doctor login
    public Optional<Doctor> login(String doctorId, String password) {
        Optional<Doctor> doctor = doctorRepository.findByDoctorId(doctorId);
        if (doctor.isPresent() && doctor.get().getPassword().equals(password)) {
            return doctor;
        }
        return Optional.empty();
    }

    // Change password
    public void changePassword(Long id, String oldPassword, String newPassword) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (!doctor.getPassword().equals(oldPassword)) {
            throw new RuntimeException("Old password is incorrect");
        }

        doctor.setPassword(newPassword);
        doctorRepository.save(doctor);
    }

    // Get doctor count
    public long getDoctorCount() {
        return doctorRepository.count();
    }

    // Get doctors by experience
    public List<Doctor> getDoctorsByExperience(int minYears) {
        return doctorRepository.findAll().stream()
                .filter(d -> d.getExperience() != null && d.getExperience() >= minYears)
                .toList();
    }
}