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
@RequestMapping("/patient")
public class PatientController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private BillingRepository billingRepository;

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // ==================== DASHBOARD ====================

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        Patient patient = patientRepository.findById(patientId).orElse(null);
        if (patient == null) {
            return "redirect:/login";
        }

        List<Appointment> allAppointments = appointmentRepository.findByPatient(patient);

        List<Appointment> upcomingAppointments = allAppointments.stream()
                .filter(a -> a.getAppointmentDateTime().isAfter(LocalDateTime.now())
                        && !a.getStatus().equals("CANCELLED"))
                .sorted((a1, a2) -> a1.getAppointmentDateTime().compareTo(a2.getAppointmentDateTime()))
                .limit(5)
                .collect(Collectors.toList());

        List<Billing> pendingBills = billingRepository.findByPatient(patient).stream()
                .filter(b -> b.getStatus().equals("PENDING"))
                .collect(Collectors.toList());

        long totalAppointments = allAppointments.size();
        long completedAppointments = allAppointments.stream().filter(a -> a.getStatus().equals("COMPLETED")).count();
        long cancelledAppointments = allAppointments.stream().filter(a -> a.getStatus().equals("CANCELLED")).count();
        long pendingBillsCount = pendingBills.size();
        long paidBillsCount = billingRepository.findByPatient(patient).stream().filter(b -> b.getStatus().equals("PAID")).count();

        double totalSpent = billingRepository.findByPatient(patient).stream()
                .filter(b -> b.getStatus().equals("PAID"))
                .mapToDouble(Billing::getNetAmount)
                .sum();

        model.addAttribute("patient", patient);
        model.addAttribute("upcomingAppointments", upcomingAppointments);
        model.addAttribute("pendingBills", pendingBills);
        model.addAttribute("totalAppointments", totalAppointments);
        model.addAttribute("completedAppointments", completedAppointments);
        model.addAttribute("cancelledAppointments", cancelledAppointments);
        model.addAttribute("pendingBillsCount", pendingBillsCount);
        model.addAttribute("paidBillsCount", paidBillsCount);
        model.addAttribute("totalSpent", totalSpent);

        return "patient/dashboard";
    }

    // ==================== PROFILE MANAGEMENT ====================

    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        Patient patient = patientRepository.findById(patientId).orElse(null);
        if (patient == null) {
            return "redirect:/login";
        }

        model.addAttribute("patient", patient);
        return "patient/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String phone,
                                @RequestParam(required = false) String address,
                                @RequestParam(required = false) String dateOfBirth,
                                @RequestParam(required = false) String gender,
                                @RequestParam(required = false) String bloodGroup,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        try {
            Patient patient = patientRepository.findById(patientId).orElse(null);
            if (patient != null) {
                patient.setName(name);
                patient.setEmail(email);
                patient.setPhone(phone);
                patient.setAddress(address);
                if (dateOfBirth != null && !dateOfBirth.isEmpty()) {
                    patient.setDateOfBirth(LocalDate.parse(dateOfBirth));
                }
                patient.setGender(gender);
                patient.setBloodGroup(bloodGroup);
                patientRepository.save(patient);

                session.setAttribute("userName", name);

                redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update profile: " + e.getMessage());
        }

        return "redirect:/patient/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "New passwords do not match!");
            return "redirect:/patient/profile";
        }

        try {
            Patient patient = patientRepository.findById(patientId).orElse(null);
            if (patient != null && patient.getPassword().equals(oldPassword)) {
                patient.setPassword(newPassword);
                patientRepository.save(patient);
                redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Current password is incorrect!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to change password: " + e.getMessage());
        }

        return "redirect:/patient/profile";
    }

    // ==================== APPOINTMENT MANAGEMENT ====================

    @GetMapping("/appointments")
    public String viewAppointments(Model model, HttpSession session) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        Patient patient = patientRepository.findById(patientId).orElse(null);
        if (patient == null) {
            return "redirect:/login";
        }

        List<Appointment> appointments = appointmentRepository.findByPatient(patient);
        appointments.sort((a1, a2) -> a2.getAppointmentDateTime().compareTo(a1.getAppointmentDateTime()));

        model.addAttribute("appointments", appointments);
        model.addAttribute("patient", patient);

        return "patient/appointments";
    }

    @GetMapping("/book-appointment")
    public String showBookAppointmentForm(Model model, HttpSession session) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        List<Doctor> doctors = doctorRepository.findAll();
        model.addAttribute("doctors", doctors);

        return "patient/book-appointment";
    }

    @GetMapping("/available-slots")
    @ResponseBody
    public List<String> getAvailableTimeSlots(@RequestParam Long doctorId, @RequestParam String date) {
        List<String> availableSlots = new ArrayList<>();

        try {
            LocalDate selectedDate = LocalDate.parse(date);
            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);

            if (doctor == null) {
                return availableSlots;
            }

            // Get booked appointments for this doctor on this date
            List<Appointment> bookedAppointments = appointmentRepository.findByDoctor(doctor).stream()
                    .filter(a -> a.getAppointmentDateTime().toLocalDate().equals(selectedDate)
                            && !a.getStatus().equals("CANCELLED"))
                    .collect(Collectors.toList());

            Set<String> bookedSlots = bookedAppointments.stream()
                    .map(a -> a.getAppointmentDateTime().format(DateTimeFormatter.ofPattern("HH:mm")))
                    .collect(Collectors.toSet());

            // Generate time slots from 9 AM to 5 PM (30-minute intervals)
            LocalDateTime startSlot = selectedDate.atTime(9, 0);
            LocalDateTime endSlot = selectedDate.atTime(17, 0);

            DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("hh:mm a");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            while (startSlot.isBefore(endSlot)) {
                String timeKey = startSlot.format(timeFormatter);
                if (!bookedSlots.contains(timeKey)) {
                    availableSlots.add(startSlot.format(displayFormatter));
                }
                startSlot = startSlot.plusMinutes(30);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return availableSlots;
    }

    @PostMapping("/book-appointment")
    public String bookAppointment(@RequestParam Long doctorId,
                                  @RequestParam String dateTime,
                                  @RequestParam String reason,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        try {
            Patient patient = patientRepository.findById(patientId).orElse(null);
            Doctor doctor = doctorRepository.findById(doctorId).orElse(null);

            if (patient == null || doctor == null) {
                redirectAttributes.addFlashAttribute("error", "Invalid patient or doctor");
                return "redirect:/patient/book-appointment";
            }

            // Parse dateTime (format: "yyyy-MM-dd HH:mm")
            LocalDateTime appointmentDateTime;
            try {
                // Try parsing with space separator
                appointmentDateTime = LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            } catch (Exception e) {
                // Try parsing with T separator (HTML5 datetime-local format)
                appointmentDateTime = LocalDateTime.parse(dateTime);
            }

            if (appointmentDateTime.isBefore(LocalDateTime.now())) {
                redirectAttributes.addFlashAttribute("error", "Cannot book appointment in the past");
                return "redirect:/patient/book-appointment";
            }

            boolean slotAvailable = appointmentRepository.findByDoctorAndDateTime(doctorId, appointmentDateTime).isEmpty();
            if (!slotAvailable) {
                redirectAttributes.addFlashAttribute("error", "This time slot is already booked");
                return "redirect:/patient/book-appointment";
            }

            Appointment appointment = new Appointment();
            appointment.setPatient(patient);
            appointment.setDoctor(doctor);
            appointment.setAppointmentDateTime(appointmentDateTime);
            appointment.setReason(reason);
            appointment.setStatus("SCHEDULED");

            appointmentRepository.save(appointment);

            redirectAttributes.addFlashAttribute("success", "Appointment booked successfully!");
            return "redirect:/patient/appointments";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to book appointment: " + e.getMessage());
            return "redirect:/patient/book-appointment";
        }
    }

    @GetMapping("/cancel-appointment/{id}")
    public String cancelAppointment(@PathVariable Long id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        try {
            Appointment appointment = appointmentRepository.findById(id).orElse(null);

            if (appointment == null) {
                redirectAttributes.addFlashAttribute("error", "Appointment not found!");
                return "redirect:/patient/appointments";
            }

            if (!appointment.getPatient().getId().equals(patientId)) {
                redirectAttributes.addFlashAttribute("error", "You don't have permission to cancel this appointment!");
                return "redirect:/patient/appointments";
            }

            if (appointment.getStatus().equals("COMPLETED")) {
                redirectAttributes.addFlashAttribute("error", "Cannot cancel a completed appointment!");
                return "redirect:/patient/appointments";
            }

            if (appointment.getStatus().equals("CANCELLED")) {
                redirectAttributes.addFlashAttribute("error", "Appointment is already cancelled!");
                return "redirect:/patient/appointments";
            }

            if (appointment.getAppointmentDateTime().isBefore(LocalDateTime.now())) {
                redirectAttributes.addFlashAttribute("error", "Cannot cancel past appointments!");
                return "redirect:/patient/appointments";
            }

            appointment.setStatus("CANCELLED");
            appointmentRepository.save(appointment);

            redirectAttributes.addFlashAttribute("success", "Appointment cancelled successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to cancel appointment: " + e.getMessage());
        }

        return "redirect:/patient/appointments";
    }

    @GetMapping("/reschedule-appointment/{id}")
    public String showRescheduleForm(@PathVariable Long id, Model model, HttpSession session) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        if (appointment == null || !appointment.getPatient().getId().equals(patientId)) {
            return "redirect:/patient/appointments";
        }

        List<Doctor> doctors = doctorRepository.findAll();
        model.addAttribute("appointment", appointment);
        model.addAttribute("doctors", doctors);

        return "patient/reschedule-appointment";
    }

    @PostMapping("/reschedule-appointment/{id}")
    public String rescheduleAppointment(@PathVariable Long id,
                                        @RequestParam Long doctorId,
                                        @RequestParam String newDateTime,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        try {
            Appointment appointment = appointmentRepository.findById(id).orElse(null);

            if (appointment == null) {
                redirectAttributes.addFlashAttribute("error", "Appointment not found!");
                return "redirect:/patient/appointments";
            }

            if (!appointment.getPatient().getId().equals(patientId)) {
                redirectAttributes.addFlashAttribute("error", "You don't have permission to modify this appointment!");
                return "redirect:/patient/appointments";
            }

            if (!appointment.getStatus().equals("SCHEDULED")) {
                redirectAttributes.addFlashAttribute("error", "Only scheduled appointments can be rescheduled!");
                return "redirect:/patient/appointments";
            }

            // Parse dateTime
            LocalDateTime newDateTimeObj;
            try {
                newDateTimeObj = LocalDateTime.parse(newDateTime);
            } catch (Exception e) {
                newDateTimeObj = LocalDateTime.parse(newDateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
            }

            if (newDateTimeObj.isBefore(LocalDateTime.now())) {
                redirectAttributes.addFlashAttribute("error", "Cannot reschedule to a past date/time!");
                return "redirect:/patient/reschedule-appointment/" + id;
            }

            Doctor newDoctor = doctorRepository.findById(doctorId).orElse(null);
            if (newDoctor == null) {
                redirectAttributes.addFlashAttribute("error", "Doctor not found!");
                return "redirect:/patient/reschedule-appointment/" + id;
            }

            boolean slotTaken = appointmentRepository.findByDoctorAndDateTime(doctorId, newDateTimeObj).isPresent();
            if (slotTaken) {
                redirectAttributes.addFlashAttribute("error", "The selected time slot is already booked!");
                return "redirect:/patient/reschedule-appointment/" + id;
            }

            appointment.setDoctor(newDoctor);
            appointment.setAppointmentDateTime(newDateTimeObj);
            appointment.setStatus("SCHEDULED");
            appointmentRepository.save(appointment);

            redirectAttributes.addFlashAttribute("success", "Appointment rescheduled successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to reschedule appointment: " + e.getMessage());
        }

        return "redirect:/patient/appointments";
    }

    // ==================== BILLING ====================

    @GetMapping("/bills")
    public String viewBills(HttpSession session, Model model) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        Patient patient = patientRepository.findById(patientId).orElse(null);
        if (patient == null) {
            return "redirect:/login";
        }

        List<Billing> bills = billingRepository.findByPatient(patient);
        bills.sort((b1, b2) -> b2.getBillDate().compareTo(b1.getBillDate()));

        long pendingCount = bills.stream().filter(b -> b.getStatus().equals("PENDING")).count();
        long paidCount = bills.stream().filter(b -> b.getStatus().equals("PAID")).count();
        double totalAmount = bills.stream().filter(b -> b.getStatus().equals("PAID")).mapToDouble(Billing::getNetAmount).sum();

        model.addAttribute("bills", bills);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("paidCount", paidCount);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("patient", patient);

        return "patient/bills";
    }

    @GetMapping("/bill/{id}")
    public String viewBillDetails(@PathVariable Long id, HttpSession session, Model model) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        Billing bill = billingRepository.findById(id).orElse(null);
        if (bill == null || !bill.getPatient().getId().equals(patientId)) {
            return "redirect:/patient/bills";
        }

        Payment payment = null;
        if (bill.getStatus().equals("PAID")) {
            payment = paymentRepository.findByBillingId(id);
        }

        model.addAttribute("bill", bill);
        model.addAttribute("payment", payment);
        model.addAttribute("todayDate", LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        return "patient/bill-receipt";
    }

    @PostMapping("/pay-bill/{id}")
    public String payBill(@PathVariable Long id,
                          @RequestParam String paymentMethod,
                          @RequestParam(required = false) String transactionId,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        try {
            Billing bill = billingRepository.findById(id).orElse(null);
            if (bill == null || !bill.getPatient().getId().equals(patientId)) {
                redirectAttributes.addFlashAttribute("error", "Bill not found!");
                return "redirect:/patient/bills";
            }

            if (bill.getStatus().equals("PAID")) {
                redirectAttributes.addFlashAttribute("error", "Bill is already paid!");
                return "redirect:/patient/bills";
            }

            Payment payment = new Payment();
            payment.setBilling(bill);
            payment.setAmount(bill.getNetAmount());
            payment.setPaymentMethod(paymentMethod);
            payment.setTransactionId(transactionId != null ? transactionId : "CASH_" + System.currentTimeMillis());
            payment.setPaymentDate(LocalDateTime.now());
            payment.setStatus("SUCCESS");
            paymentRepository.save(payment);

            bill.setStatus("PAID");
            billingRepository.save(bill);

            redirectAttributes.addFlashAttribute("success", "Payment successful! Bill has been paid.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Payment failed: " + e.getMessage());
        }

        return "redirect:/patient/bills";
    }

    // ==================== MEDICAL HISTORY ====================

    @GetMapping("/medical-history")
    public String viewMedicalHistory(HttpSession session, Model model) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        List<Treatment> treatments = treatmentRepository.findByPatientId(patientId);
        treatments.sort((t1, t2) -> t2.getTreatmentDate().compareTo(t1.getTreatmentDate()));

        long totalPrescriptions = 0;
        for (Treatment t : treatments) {
            totalPrescriptions += t.getPrescriptions().size();
        }

        model.addAttribute("treatments", treatments);
        model.addAttribute("totalPrescriptions", totalPrescriptions);

        String lastVisitDate = treatments.isEmpty() ? "No visits" :
                treatments.get(0).getTreatmentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        model.addAttribute("lastVisitDate", lastVisitDate);

        return "patient/medical-history";
    }

    @GetMapping("/view-treatment/{id}")
    public String viewTreatment(@PathVariable Long id, Model model, HttpSession session) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        Treatment treatment = treatmentRepository.findById(id).orElse(null);
        if (treatment == null || !treatment.getPatient().getId().equals(patientId)) {
            return "redirect:/patient/medical-history";
        }

        model.addAttribute("treatment", treatment);
        return "patient/view-treatment";
    }
}