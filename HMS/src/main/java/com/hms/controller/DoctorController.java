package com.hms.controller;

import com.hms.model.*;
import com.hms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorAvailabilityRepository availabilityRepository;

    // ==================== DASHBOARD ====================

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "redirect:/login";
        }

        List<Appointment> allAppointments = appointmentRepository.findByDoctor(doctor);
        List<Appointment> todayAppointments = allAppointments.stream()
                .filter(a -> a.getAppointmentDateTime().toLocalDate().equals(LocalDateTime.now().toLocalDate())
                        && !a.getStatus().equals("CANCELLED"))
                .toList();

        long totalPatients = allAppointments.stream().map(Appointment::getPatient).distinct().count();
        long totalAppointments = allAppointments.size();
        long completedAppointments = allAppointments.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count();

        model.addAttribute("doctor", doctor);
        model.addAttribute("totalPatients", totalPatients);
        model.addAttribute("totalAppointments", totalAppointments);
        model.addAttribute("completedAppointments", completedAppointments);
        model.addAttribute("todayAppointments", todayAppointments);

        return "doctor/dashboard";
    }

    // ==================== PROFILE MANAGEMENT ====================

    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "redirect:/login";
        }

        model.addAttribute("doctor", doctor);
        return "doctor/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String phone,
                                @RequestParam(required = false) String specialization,
                                @RequestParam(required = false) String qualification,
                                @RequestParam(required = false) Integer experience,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        try {
            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
            if (doctor != null) {
                doctor.setName(name);
                doctor.setEmail(email);
                doctor.setPhone(phone);
                if (specialization != null && !specialization.isEmpty()) {
                    doctor.setSpecialization(specialization);
                }
                if (qualification != null && !qualification.isEmpty()) {
                    doctor.setQualification(qualification);
                }
                if (experience != null) {
                    doctor.setExperience(experience);
                }
                doctorRepository.save(doctor);

                // Update session name
                session.setAttribute("userName", name);

                redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Doctor not found!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update profile: " + e.getMessage());
        }

        return "redirect:/doctor/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "New passwords do not match!");
            return "redirect:/doctor/profile";
        }

        try {
            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
            if (doctor != null && doctor.getPassword().equals(oldPassword)) {
                doctor.setPassword(newPassword);
                doctorRepository.save(doctor);
                redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Current password is incorrect!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to change password: " + e.getMessage());
        }

        return "redirect:/doctor/profile";
    }

    // ==================== APPOINTMENT MANAGEMENT ====================

    @GetMapping("/appointments")
    public String viewAppointments(HttpSession session, Model model) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "redirect:/login";
        }

        List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);
        appointments.sort((a1, a2) -> a1.getAppointmentDateTime().compareTo(a2.getAppointmentDateTime()));

        model.addAttribute("appointments", appointments);
        model.addAttribute("doctor", doctor);

        return "doctor/appointments";
    }

    @GetMapping("/appointments/filter")
    @ResponseBody
    public Map<String, Object> filterAppointments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpSession session) {

        Long doctorId = (Long) session.getAttribute("userId");
        Map<String, Object> response = new HashMap<>();

        try {
            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
            if (doctor == null) {
                response.put("success", false);
                response.put("error", "Doctor not found");
                return response;
            }

            List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);

            if (status != null && !status.isEmpty() && !status.equals("all")) {
                appointments = appointments.stream()
                        .filter(a -> a.getStatus().equals(status))
                        .collect(Collectors.toList());
            }

            if (patientName != null && !patientName.isEmpty()) {
                appointments = appointments.stream()
                        .filter(a -> a.getPatient().getName().toLowerCase().contains(patientName.toLowerCase()))
                        .collect(Collectors.toList());
            }

            if (startDate != null) {
                appointments = appointments.stream()
                        .filter(a -> !a.getAppointmentDateTime().toLocalDate().isBefore(startDate))
                        .collect(Collectors.toList());
            }

            if (endDate != null) {
                appointments = appointments.stream()
                        .filter(a -> !a.getAppointmentDateTime().toLocalDate().isAfter(endDate))
                        .collect(Collectors.toList());
            }

            appointments.sort((a1, a2) -> a1.getAppointmentDateTime().compareTo(a2.getAppointmentDateTime()));

            List<Map<String, Object>> appointmentList = new ArrayList<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (Appointment appt : appointments) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", appt.getId());
                map.put("patientName", appt.getPatient().getName());
                map.put("patientId", appt.getPatient().getPatientId());
                map.put("patientPhone", appt.getPatient().getPhone());
                map.put("patientEmail", appt.getPatient().getEmail());
                map.put("dateTime", appt.getAppointmentDateTime().format(formatter));
                map.put("reason", appt.getReason());
                map.put("status", appt.getStatus());
                map.put("hasTreatment", appt.getTreatment() != null);
                appointmentList.add(map);
            }

            response.put("success", true);
            response.put("appointments", appointmentList);
            response.put("count", appointmentList.size());

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    @GetMapping("/appointment/{id}")
    @ResponseBody
    public Map<String, Object> getAppointmentDetails(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long doctorId = (Long) session.getAttribute("userId");
            Appointment appointment = appointmentRepository.findById(id).orElse(null);

            if (appointment == null || !appointment.getDoctor().getId().equals(doctorId)) {
                response.put("success", false);
                response.put("error", "Appointment not found");
                return response;
            }

            response.put("success", true);
            response.put("id", appointment.getId());
            response.put("patientName", appointment.getPatient().getName());
            response.put("patientId", appointment.getPatient().getPatientId());
            response.put("dateTime", appointment.getAppointmentDateTime().toString());
            response.put("reason", appointment.getReason());
            response.put("status", appointment.getStatus());

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    @PostMapping("/appointment/edit/{id}")
    @ResponseBody
    public Map<String, Object> editAppointment(@PathVariable Long id,
                                               @RequestParam String dateTime,
                                               @RequestParam String reason,
                                               HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long doctorId = (Long) session.getAttribute("userId");
            Appointment appointment = appointmentRepository.findById(id).orElse(null);

            if (appointment == null || !appointment.getDoctor().getId().equals(doctorId)) {
                response.put("success", false);
                response.put("error", "Appointment not found or unauthorized");
                return response;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            LocalDateTime newDateTime = LocalDateTime.parse(dateTime, formatter);

            appointment.setAppointmentDateTime(newDateTime);
            appointment.setReason(reason);
            appointmentRepository.save(appointment);

            response.put("success", true);
            response.put("message", "Appointment updated successfully");

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    @PostMapping("/appointment/cancel/{id}")
    @ResponseBody
    public Map<String, Object> cancelAppointment(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long doctorId = (Long) session.getAttribute("userId");
            Appointment appointment = appointmentRepository.findById(id).orElse(null);

            if (appointment == null || !appointment.getDoctor().getId().equals(doctorId)) {
                response.put("success", false);
                response.put("error", "Appointment not found or unauthorized");
                return response;
            }

            if (appointment.getStatus().equals("COMPLETED")) {
                response.put("success", false);
                response.put("error", "Cannot cancel a completed appointment");
                return response;
            }

            appointment.setStatus("CANCELLED");
            appointmentRepository.save(appointment);

            response.put("success", true);
            response.put("message", "Appointment cancelled successfully");

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    @PostMapping("/appointment/complete/{id}")
    @ResponseBody
    public Map<String, Object> completeAppointment(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long doctorId = (Long) session.getAttribute("userId");
            Appointment appointment = appointmentRepository.findById(id).orElse(null);

            if (appointment == null || !appointment.getDoctor().getId().equals(doctorId)) {
                response.put("success", false);
                response.put("error", "Appointment not found or unauthorized");
                return response;
            }

            appointment.setStatus("COMPLETED");
            appointmentRepository.save(appointment);

            response.put("success", true);
            response.put("message", "Appointment marked as completed");
            response.put("appointmentId", appointment.getId());

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    // ==================== TREATMENT MANAGEMENT ====================

    @GetMapping("/treatments")
    public String viewTreatments(Model model, HttpSession session) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        List<Treatment> treatments = treatmentRepository.findByDoctorId(doctorId);
        treatments.sort((t1, t2) -> t2.getTreatmentDate().compareTo(t1.getTreatmentDate()));

        int totalTreatments = treatments.size();
        int totalPrescriptions = 0;
        Set<Long> uniquePatients = new HashSet<>();

        for (Treatment treatment : treatments) {
            totalPrescriptions += treatment.getPrescriptions().size();
            uniquePatients.add(treatment.getPatient().getId());
        }

        model.addAttribute("treatments", treatments);
        model.addAttribute("totalTreatments", totalTreatments);
        model.addAttribute("totalPrescriptions", totalPrescriptions);
        model.addAttribute("uniquePatients", uniquePatients.size());

        return "doctor/treatments";
    }

    @GetMapping("/treatments/filter")
    @ResponseBody
    public Map<String, Object> filterTreatments(
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) String diagnosis,
            @RequestParam(required = false) String dateRange,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            HttpSession session) {

        Long doctorId = (Long) session.getAttribute("userId");
        Map<String, Object> response = new HashMap<>();

        try {
            List<Treatment> treatments = treatmentRepository.findByDoctorId(doctorId);

            if (patientName != null && !patientName.isEmpty()) {
                treatments = treatments.stream()
                        .filter(t -> t.getPatient().getName().toLowerCase().contains(patientName.toLowerCase()))
                        .collect(Collectors.toList());
            }

            if (patientId != null && !patientId.isEmpty()) {
                treatments = treatments.stream()
                        .filter(t -> t.getPatient().getPatientId().toLowerCase().contains(patientId.toLowerCase()))
                        .collect(Collectors.toList());
            }

            if (diagnosis != null && !diagnosis.isEmpty()) {
                treatments = treatments.stream()
                        .filter(t -> t.getDiagnosis().toLowerCase().contains(diagnosis.toLowerCase()))
                        .collect(Collectors.toList());
            }

            LocalDate today = LocalDate.now();
            if (dateRange != null) {
                switch (dateRange) {
                    case "today":
                        treatments = treatments.stream()
                                .filter(t -> t.getTreatmentDate().toLocalDate().equals(today))
                                .collect(Collectors.toList());
                        break;
                    case "week":
                        treatments = treatments.stream()
                                .filter(t -> t.getTreatmentDate().toLocalDate().isAfter(today.minusDays(7)))
                                .collect(Collectors.toList());
                        break;
                    case "month":
                        treatments = treatments.stream()
                                .filter(t -> t.getTreatmentDate().toLocalDate().isAfter(today.minusDays(30)))
                                .collect(Collectors.toList());
                        break;
                }
            }

            if (startDate != null) {
                treatments = treatments.stream()
                        .filter(t -> !t.getTreatmentDate().toLocalDate().isBefore(startDate))
                        .collect(Collectors.toList());
            }

            if (endDate != null) {
                treatments = treatments.stream()
                        .filter(t -> !t.getTreatmentDate().toLocalDate().isAfter(endDate))
                        .collect(Collectors.toList());
            }

            treatments.sort((t1, t2) -> t2.getTreatmentDate().compareTo(t1.getTreatmentDate()));

            List<Map<String, Object>> treatmentList = new ArrayList<>();
            int totalPrescriptions = 0;
            Set<Long> uniquePatients = new HashSet<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Treatment t : treatments) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", t.getId());
                map.put("date", t.getTreatmentDate().format(formatter));
                map.put("patientName", t.getPatient().getName());
                map.put("patientId", t.getPatient().getPatientId());
                map.put("phone", t.getPatient().getPhone());
                map.put("diagnosis", t.getDiagnosis());
                map.put("treatmentPlan", t.getTreatmentPlan());
                map.put("prescriptionCount", t.getPrescriptions().size());
                treatmentList.add(map);

                totalPrescriptions += t.getPrescriptions().size();
                uniquePatients.add(t.getPatient().getId());
            }

            response.put("success", true);
            response.put("treatments", treatmentList);
            response.put("totalTreatments", treatmentList.size());
            response.put("totalPrescriptions", totalPrescriptions);
            response.put("uniquePatients", uniquePatients.size());

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    @GetMapping("/add-treatment")
    public String addTreatmentForm(Model model, HttpSession session) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        List<Patient> patients = patientRepository.findAll();
        model.addAttribute("patients", patients);
        model.addAttribute("todayDate", LocalDate.now().toString());

        return "doctor/add-treatment";
    }

    @GetMapping("/add-treatment-from-appointment/{appointmentId}")
    public String addTreatmentFromAppointment(@PathVariable Long appointmentId, Model model, HttpSession session) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
        if (appointment == null || !appointment.getDoctor().getId().equals(doctorId)) {
            return "redirect:/doctor/appointments";
        }

        Patient patient = appointment.getPatient();

        model.addAttribute("patient", patient);
        model.addAttribute("appointment", appointment);
        model.addAttribute("appointmentId", appointment.getId());
        model.addAttribute("patientId", patient.getId());
        model.addAttribute("todayDate", LocalDate.now().toString());
        model.addAttribute("appointmentDateTime", appointment.getAppointmentDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        model.addAttribute("appointmentReason", appointment.getReason());

        List<Patient> patients = patientRepository.findAll();
        model.addAttribute("patients", patients);

        return "doctor/add-treatment-from-appointment";
    }

    @PostMapping("/add-treatment")
    @ResponseBody
    public Map<String, Object> addTreatment(@RequestParam Long patientId,
                                            @RequestParam(required = false) Long appointmentId,
                                            @RequestParam String diagnosis,
                                            @RequestParam String symptoms,
                                            @RequestParam String treatmentPlan,
                                            @RequestParam(required = false) String notes,
                                            HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long doctorId = (Long) session.getAttribute("userId");
            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
            Patient patient = patientRepository.findById(patientId).orElse(null);

            if (doctor == null || patient == null) {
                response.put("success", false);
                response.put("error", "Doctor or Patient not found");
                return response;
            }

            Treatment treatment = new Treatment();
            treatment.setPatient(patient);
            treatment.setDoctor(doctor);
            treatment.setDiagnosis(diagnosis);
            treatment.setSymptoms(symptoms);
            treatment.setTreatmentPlan(treatmentPlan);
            treatment.setNotes(notes);
            treatment.setTreatmentDate(LocalDateTime.now());

            if (appointmentId != null && appointmentId > 0) {
                Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);
                if (appointment != null) {
                    treatment.setAppointment(appointment);
                    appointment.setStatus("COMPLETED");
                    appointmentRepository.save(appointment);
                }
            }

            Treatment savedTreatment = treatmentRepository.save(treatment);

            response.put("success", true);
            response.put("message", "Treatment added successfully");
            response.put("treatmentId", savedTreatment.getId());

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    @GetMapping("/treatment/{id}")
    @ResponseBody
    public Map<String, Object> getTreatmentDetails(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long doctorId = (Long) session.getAttribute("userId");
            Treatment treatment = treatmentRepository.findById(id).orElse(null);

            if (treatment == null || !treatment.getDoctor().getId().equals(doctorId)) {
                response.put("success", false);
                response.put("error", "Treatment not found");
                return response;
            }

            response.put("success", true);
            response.put("id", treatment.getId());
            response.put("patientName", treatment.getPatient().getName());
            response.put("patientId", treatment.getPatient().getPatientId());
            response.put("patientPhone", treatment.getPatient().getPhone());
            response.put("patientEmail", treatment.getPatient().getEmail());
            response.put("diagnosis", treatment.getDiagnosis());
            response.put("symptoms", treatment.getSymptoms());
            response.put("treatmentPlan", treatment.getTreatmentPlan());
            response.put("notes", treatment.getNotes());

            List<Map<String, Object>> prescriptions = new ArrayList<>();
            for (Prescription p : treatment.getPrescriptions()) {
                Map<String, Object> pres = new HashMap<>();
                pres.put("id", p.getId());
                pres.put("medicineName", p.getMedicineName());
                pres.put("dosage", p.getDosage());
                pres.put("frequency", p.getFrequency());
                pres.put("duration", p.getDuration());
                pres.put("instructions", p.getInstructions());
                prescriptions.add(pres);
            }
            response.put("prescriptions", prescriptions);

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    // ==================== PRESCRIPTION MANAGEMENT ====================

    @GetMapping("/prescription/generate/{treatmentId}")
    public String generatePrescription(@PathVariable Long treatmentId, Model model, HttpSession session) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        Treatment treatment = treatmentRepository.findById(treatmentId).orElse(null);

        if (treatment == null) {
            model.addAttribute("error", "Treatment not found with ID: " + treatmentId);
            return "doctor/error";
        }

        if (!treatment.getDoctor().getId().equals(doctorId)) {
            return "redirect:/doctor/treatments";
        }

        List<Prescription> prescriptions = prescriptionRepository.findByTreatment(treatment);

        model.addAttribute("treatment", treatment);
        model.addAttribute("prescriptions", prescriptions);
        model.addAttribute("todayDate", LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        return "doctor/prescription-generator";
    }

    @PostMapping("/prescription/save")
    @ResponseBody
    public Map<String, Object> savePrescription(@RequestParam Long treatmentId,
                                                @RequestParam List<String> medicineNames,
                                                @RequestParam List<String> dosages,
                                                @RequestParam List<String> frequencies,
                                                @RequestParam List<Integer> durations,
                                                @RequestParam(required = false) List<String> instructions,
                                                @RequestParam(required = false) String prescriptionNotes,
                                                @RequestParam(required = false) Integer refillCount,
                                                HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long doctorId = (Long) session.getAttribute("userId");
            Treatment treatment = treatmentRepository.findById(treatmentId).orElse(null);

            if (treatment == null || !treatment.getDoctor().getId().equals(doctorId)) {
                response.put("success", false);
                response.put("error", "Treatment not found or unauthorized");
                return response;
            }

            String prescriptionNumber = "RX" + System.currentTimeMillis();

            List<Prescription> existingPrescriptions = prescriptionRepository.findByTreatment(treatment);
            prescriptionRepository.deleteAll(existingPrescriptions);

            for (int i = 0; i < medicineNames.size(); i++) {
                if (medicineNames.get(i) != null && !medicineNames.get(i).trim().isEmpty()) {
                    Prescription prescription = new Prescription();
                    prescription.setTreatment(treatment);
                    prescription.setPatient(treatment.getPatient());
                    prescription.setDoctor(treatment.getDoctor());
                    prescription.setMedicineName(medicineNames.get(i));
                    prescription.setDosage(dosages.get(i));
                    prescription.setFrequency(frequencies.get(i));
                    prescription.setDuration(durations.get(i));

                    String inst = (instructions != null && i < instructions.size()) ? instructions.get(i) : "";
                    if (prescriptionNotes != null && !prescriptionNotes.isEmpty()) {
                        inst = inst + (inst.isEmpty() ? "" : " | ") + "Note: " + prescriptionNotes;
                    }
                    prescription.setInstructions(inst);
                    prescription.setPrescriptionDate(LocalDateTime.now());
                    prescription.setPrescriptionNumber(prescriptionNumber + "-" + (i + 1));
                    prescription.setStatus("ACTIVE");
                    prescription.setRefillCount(refillCount != null ? refillCount : 0);

                    prescriptionRepository.save(prescription);
                }
            }

            response.put("success", true);
            response.put("message", "Prescription saved successfully");
            response.put("prescriptionNumber", prescriptionNumber);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    // ==================== PATIENT INFO ====================

    @GetMapping("/get-patient/{id}")
    @ResponseBody
    public Map<String, Object> getPatientDetails(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            Patient patient = patientRepository.findById(id).orElse(null);
            if (patient != null) {
                response.put("success", true);
                response.put("name", patient.getName());
                response.put("patientId", patient.getPatientId());
                response.put("phone", patient.getPhone());
                response.put("email", patient.getEmail());
                response.put("age", patient.getDateOfBirth() != null ?
                        java.time.Period.between(patient.getDateOfBirth(), LocalDate.now()).getYears() : "N/A");
                response.put("gender", patient.getGender() != null ? patient.getGender() : "N/A");
                response.put("bloodGroup", patient.getBloodGroup() != null ? patient.getBloodGroup() : "N/A");
                response.put("address", patient.getAddress());
            } else {
                response.put("success", false);
                response.put("error", "Patient not found");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }

        return response;
    }

    // ==================== AVAILABILITY MANAGEMENT ====================

    @GetMapping("/availability")
    public String manageAvailability(HttpSession session, Model model) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return "redirect:/login";
        }

        List<DoctorAvailability> availability = availabilityRepository.findByDoctor(doctor);

        for (DoctorAvailability slot : availability) {
            if (slot.getStartTime() != null && slot.getEndTime() != null) {
                long hours = java.time.Duration.between(slot.getStartTime(), slot.getEndTime()).toHours();
                slot.setDuration(hours + " hours");
            }
        }

        model.addAttribute("availability", availability);
        model.addAttribute("doctor", doctor);
        return "doctor/availability";
    }

    @PostMapping("/availability/add")
    public String addAvailability(@RequestParam String dayOfWeek,
                                  @RequestParam String startTime,
                                  @RequestParam String endTime,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Long doctorId = (Long) session.getAttribute("userId");
        if (doctorId == null) {
            return "redirect:/login";
        }

        try {
            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
            if (doctor == null) {
                return "redirect:/login";
            }

            DoctorAvailability availability = new DoctorAvailability();
            availability.setDoctor(doctor);
            availability.setDayOfWeek(dayOfWeek);

            LocalDateTime now = LocalDateTime.now();
            String[] startParts = startTime.split(":");
            String[] endParts = endTime.split(":");

            LocalDateTime startDateTime = now.withHour(Integer.parseInt(startParts[0]))
                    .withMinute(Integer.parseInt(startParts[1]))
                    .withSecond(0);
            LocalDateTime endDateTime = now.withHour(Integer.parseInt(endParts[0]))
                    .withMinute(Integer.parseInt(endParts[1]))
                    .withSecond(0);

            availability.setStartTime(startDateTime);
            availability.setEndTime(endDateTime);
            availability.setIsAvailable(true);

            availabilityRepository.save(availability);
            redirectAttributes.addFlashAttribute("success", "Availability slot added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add availability slot: " + e.getMessage());
        }

        return "redirect:/doctor/availability";
    }

    @GetMapping("/availability/delete/{id}")
    public String deleteAvailability(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            availabilityRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Availability slot deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete availability slot: " + e.getMessage());
        }
        return "redirect:/doctor/availability";
    }

    @GetMapping("/availability/weekly")
    @ResponseBody
    public Map<String, List<Map<String, String>>> getWeeklySchedule(HttpSession session) {
        Long doctorId = (Long) session.getAttribute("userId");
        Map<String, List<Map<String, String>>> weeklySchedule = new LinkedHashMap<>();

        if (doctorId != null) {
            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
            if (doctor != null) {
                List<DoctorAvailability> slots = availabilityRepository.findByDoctor(doctor);

                String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
                for (String day : days) {
                    weeklySchedule.put(day, new ArrayList<>());
                }

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
                for (DoctorAvailability slot : slots) {
                    if (slot.getIsAvailable()) {
                        List<Map<String, String>> daySlots = weeklySchedule.get(slot.getDayOfWeek());
                        if (daySlots != null) {
                            Map<String, String> timeSlot = new HashMap<>();
                            timeSlot.put("startTime", slot.getStartTime().format(formatter));
                            timeSlot.put("endTime", slot.getEndTime().format(formatter));
                            daySlots.add(timeSlot);
                        }
                    }
                }
            }
        }

        return weeklySchedule;
    }
}