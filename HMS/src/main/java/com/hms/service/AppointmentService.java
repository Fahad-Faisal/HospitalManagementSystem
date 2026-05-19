package com.hms.service;

import com.hms.model.Appointment;
import com.hms.model.Doctor;
import com.hms.model.Patient;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private DoctorService doctorService;

    // Book a new appointment
    public Appointment bookAppointment(Long patientId, Long doctorId, LocalDateTime dateTime, String reason) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Check if doctor is available
        if (!doctorService.isDoctorAvailable(doctorId, dateTime)) {
            throw new RuntimeException("Doctor is not available at the selected time");
        }

        // Check for duplicate appointment
        if (appointmentRepository.findByDoctorAndDateTime(doctorId, dateTime).isPresent()) {
            throw new RuntimeException("This time slot is already booked");
        }

        // Check if patient has another appointment at the same time
        boolean hasConflict = appointmentRepository.findByPatient(patient).stream()
                .anyMatch(a -> a.getAppointmentDateTime().equals(dateTime) &&
                        !a.getStatus().equals("CANCELLED"));

        if (hasConflict) {
            throw new RuntimeException("You already have an appointment at this time");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDateTime(dateTime);
        appointment.setReason(reason);
        appointment.setStatus("SCHEDULED");

        return appointmentRepository.save(appointment);
    }

    // Cancel appointment
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getAppointmentDateTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot cancel past appointments");
        }

        appointment.setStatus("CANCELLED");
        appointmentRepository.save(appointment);
    }

    // Reschedule appointment
    public Appointment rescheduleAppointment(Long appointmentId, Long newDoctorId, LocalDateTime newDateTime) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (appointment.getAppointmentDateTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot reschedule past appointments");
        }

        Doctor newDoctor = doctorRepository.findById(newDoctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Check availability for new time
        if (!doctorService.isDoctorAvailable(newDoctorId, newDateTime)) {
            throw new RuntimeException("Doctor is not available at the selected time");
        }

        // Check for duplicate
        if (appointmentRepository.findByDoctorAndDateTime(newDoctorId, newDateTime).isPresent()) {
            throw new RuntimeException("This time slot is already booked");
        }

        appointment.setDoctor(newDoctor);
        appointment.setAppointmentDateTime(newDateTime);
        appointment.setStatus("RESCHEDULED");

        return appointmentRepository.save(appointment);
    }

    // Update appointment status
    public void updateAppointmentStatus(Long appointmentId, String status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(status);
        appointmentRepository.save(appointment);
    }

    // Get appointments for a patient
    public List<Appointment> getPatientAppointments(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return appointmentRepository.findByPatient(patient);
    }

    // Get appointments for a doctor
    public List<Appointment> getDoctorAppointments(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        return appointmentRepository.findByDoctor(doctor);
    }

    // Get upcoming appointments for patient
    public List<Appointment> getUpcomingAppointmentsForPatient(Patient patient) {
        return appointmentRepository.findByPatient(patient).stream()
                .filter(a -> a.getAppointmentDateTime().isAfter(LocalDateTime.now()) &&
                        !a.getStatus().equals("CANCELLED"))
                .sorted((a1, a2) -> a1.getAppointmentDateTime().compareTo(a2.getAppointmentDateTime()))
                .collect(Collectors.toList());
    }

    // Get upcoming appointments for doctor
    public List<Appointment> getUpcomingAppointmentsForDoctor(Doctor doctor) {
        return appointmentRepository.findByDoctor(doctor).stream()
                .filter(a -> a.getAppointmentDateTime().isAfter(LocalDateTime.now()) &&
                        a.getStatus().equals("SCHEDULED"))
                .sorted((a1, a2) -> a1.getAppointmentDateTime().compareTo(a2.getAppointmentDateTime()))
                .collect(Collectors.toList());
    }

    // Get today's appointments for doctor
    public List<Appointment> getTodaysAppointmentsForDoctor(Doctor doctor) {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        return appointmentRepository.findByDoctor(doctor).stream()
                .filter(a -> a.getAppointmentDateTime().isAfter(startOfDay) &&
                        a.getAppointmentDateTime().isBefore(endOfDay))
                .collect(Collectors.toList());
    }

    // Get today's appointments for patient
    public List<Appointment> getTodaysAppointmentsForPatient(Patient patient) {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        return appointmentRepository.findByPatient(patient).stream()
                .filter(a -> a.getAppointmentDateTime().isAfter(startOfDay) &&
                        a.getAppointmentDateTime().isBefore(endOfDay))
                .collect(Collectors.toList());
    }

    // Get available time slots for a doctor on a specific date
    public List<LocalDateTime> getAvailableTimeSlots(Long doctorId, LocalDateTime date) {
        List<LocalDateTime> availableSlots = new java.util.ArrayList<>();

        // Working hours: 9 AM to 5 PM, 30-minute slots
        LocalDateTime startTime = date.withHour(9).withMinute(0);
        LocalDateTime endTime = date.withHour(17).withMinute(0);

        // Get booked appointments for the doctor on this date
        List<Appointment> bookedAppointments = getDoctorAppointments(doctorId).stream()
                .filter(a -> a.getAppointmentDateTime().toLocalDate().equals(date.toLocalDate()) &&
                        !a.getStatus().equals("CANCELLED"))
                .collect(Collectors.toList());

        // Generate time slots
        while (startTime.isBefore(endTime)) {
            final LocalDateTime slot = startTime;
            boolean isBooked = bookedAppointments.stream()
                    .anyMatch(a -> a.getAppointmentDateTime().equals(slot));

            if (!isBooked && doctorService.isDoctorAvailable(doctorId, slot)) {
                availableSlots.add(slot);
            }

            startTime = startTime.plusMinutes(30);
        }

        return availableSlots;
    }

   //  Get appointment statistics for a doctor
//    public Object getDoctorAppointmentStats(Long doctorId) {
//        List<Appointment> appointments = getDoctorAppointments(doctorId);
//
//        long total = appointments.size();
//        long scheduled = appointments.stream().filter(a -> a.getStatus().equals("SCHEDULED")).count();
//        long completed = appointments.stream().filter(a -> a.getStatus().equals("COMPLETED")).count();
//        long cancelled = appointments.stream().filter(a -> a.getStatus().equals("CANCELLED")).count();
//
//        return new Object() {
//            public final long total = total;
//            public final long scheduled = scheduled;
//            public final long completed = completed;
//            public final long cancelled = cancelled;
//        };
//    }
}