package com.hms.controller;

import com.hms.model.Appointment;
import com.hms.model.Doctor;
import com.hms.model.Patient;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.DoctorRepository;
import com.hms.repository.PatientRepository;
import com.hms.service.AppointmentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentService appointmentService;

    // View all appointments (Admin)
    @GetMapping("/admin/all")
    public String viewAllAppointments(Model model) {
        List<Appointment> appointments = appointmentRepository.findAll();
        model.addAttribute("appointments", appointments);
        return "admin/appointments";
    }

    // View appointments for a specific doctor
    @GetMapping("/doctor/{doctorId}")
    public String viewDoctorAppointments(@PathVariable Long doctorId, Model model, HttpSession session) {
        Long loggedDoctorId = (Long) session.getAttribute("userId");
        if (!loggedDoctorId.equals(doctorId)) {
            return "redirect:/doctor/dashboard";
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);
        model.addAttribute("appointments", appointments);
        model.addAttribute("doctor", doctor);
        return "doctor/appointments";
    }

    // View appointments for a specific patient
    @GetMapping("/patient/{patientId}")
    public String viewPatientAppointments(@PathVariable Long patientId, Model model, HttpSession session) {
        Long loggedPatientId = (Long) session.getAttribute("userId");
        if (!loggedPatientId.equals(patientId)) {
            return "redirect:/patient/dashboard";
        }

        Patient patient = patientRepository.findById(patientId).orElse(null);
        List<Appointment> appointments = appointmentRepository.findByPatient(patient);
        model.addAttribute("appointments", appointments);
        model.addAttribute("patient", patient);
        return "patient/appointments";
    }

    // Book new appointment (Patient)
    @GetMapping("/book")
    public String showBookAppointmentForm(Model model, HttpSession session) {
        Long patientId = (Long) session.getAttribute("userId");
        if (patientId == null) {
            return "redirect:/login";
        }

        List<Doctor> doctors = doctorRepository.findAll();
        model.addAttribute("doctors", doctors);
        model.addAttribute("appointment", new Appointment());
        return "patient/book-appointment";
    }

    @PostMapping("/book")
    public String bookAppointment(@RequestParam Long doctorId,
                                  @RequestParam LocalDateTime dateTime,
                                  @RequestParam String reason,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Long patientId = (Long) session.getAttribute("userId");

        try {
            Appointment appointment = appointmentService.bookAppointment(patientId, doctorId, dateTime, reason);
            redirectAttributes.addFlashAttribute("success", "Appointment booked successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/patient/appointments";
    }

    // Cancel appointment
    @PostMapping("/cancel/{id}")
    public String cancelAppointment(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        String userType = (String) session.getAttribute("userType");
        Appointment appointment = appointmentRepository.findById(id).orElse(null);

        if (appointment == null) {
            redirectAttributes.addFlashAttribute("error", "Appointment not found!");
            return "redirect:/" + userType + "/dashboard";
        }

        try {
            appointmentService.cancelAppointment(id);
            redirectAttributes.addFlashAttribute("success", "Appointment cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/" + userType + "/appointments";
    }

    // Reschedule appointment
    @GetMapping("/reschedule/{id}")
    public String showRescheduleForm(@PathVariable Long id, Model model, HttpSession session) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        List<Doctor> doctors = doctorRepository.findAll();

        model.addAttribute("appointment", appointment);
        model.addAttribute("doctors", doctors);
        return "patient/reschedule-appointment";
    }

    @PostMapping("/reschedule/{id}")
    public String rescheduleAppointment(@PathVariable Long id,
                                        @RequestParam Long doctorId,
                                        @RequestParam LocalDateTime newDateTime,
                                        HttpSession session,
                                        RedirectAttributes redirectAttributes) {
        String userType = (String) session.getAttribute("userType");

        try {
            appointmentService.rescheduleAppointment(id, doctorId, newDateTime);
            redirectAttributes.addFlashAttribute("success", "Appointment rescheduled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/" + userType + "/appointments";
    }

    // Get available time slots for a doctor (AJAX endpoint)
    @GetMapping("/available-slots/{doctorId}")
    @ResponseBody
    public List<LocalDateTime> getAvailableSlots(@PathVariable Long doctorId,
                                                 @RequestParam String date) {
        return appointmentService.getAvailableTimeSlots(doctorId, LocalDateTime.parse(date));
    }

    // Update appointment status
    @PostMapping("/update-status/{id}")
    public String updateAppointmentStatus(@PathVariable Long id,
                                          @RequestParam String status,
                                          HttpSession session,
                                          RedirectAttributes redirectAttributes) {
        String userType = (String) session.getAttribute("userType");

        try {
            appointmentService.updateAppointmentStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Appointment status updated!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/" + userType + "/appointments";
    }

    // Admin: Delete appointment
    @GetMapping("/admin/delete/{id}")
    public String deleteAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            appointmentRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Appointment deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete appointment!");
        }
        return "redirect:/admin/appointments";
    }

    // Today's appointments
    @GetMapping("/today")
    public String getTodayAppointments(Model model, HttpSession session) {
        String userType = (String) session.getAttribute("userType");
        Long userId = (Long) session.getAttribute("userId");

        List<Appointment> todayAppointments;

        if ("doctor".equals(userType)) {
            Doctor doctor = doctorRepository.findById(userId).orElse(null);
            todayAppointments = appointmentService.getTodaysAppointmentsForDoctor(doctor);
            model.addAttribute("appointments", todayAppointments);
            return "doctor/today-appointments";
        } else if ("patient".equals(userType)) {
            Patient patient = patientRepository.findById(userId).orElse(null);
            todayAppointments = appointmentService.getTodaysAppointmentsForPatient(patient);
            model.addAttribute("appointments", todayAppointments);
            return "patient/today-appointments";
        }

        return "redirect:/" + userType + "/dashboard";
    }

    // Upcoming appointments
    @GetMapping("/upcoming")
    public String getUpcomingAppointments(Model model, HttpSession session) {
        String userType = (String) session.getAttribute("userType");
        Long userId = (Long) session.getAttribute("userId");

        List<Appointment> upcomingAppointments;

        if ("doctor".equals(userType)) {
            Doctor doctor = doctorRepository.findById(userId).orElse(null);
            upcomingAppointments = appointmentService.getUpcomingAppointmentsForDoctor(doctor);
            model.addAttribute("appointments", upcomingAppointments);
            return "doctor/upcoming-appointments";
        } else if ("patient".equals(userType)) {
            Patient patient = patientRepository.findById(userId).orElse(null);
            upcomingAppointments = appointmentService.getUpcomingAppointmentsForPatient(patient);
            model.addAttribute("appointments", upcomingAppointments);
            return "patient/upcoming-appointments";
        }

        return "redirect:/" + userType + "/dashboard";
    }

//    @GetMapping("/available-slots/{doctorId}")
//    @ResponseBody
//    public List<String> getAvailableTimeSlots(@PathVariable Long doctorId, @RequestParam String date) {
//        List<String> slots = new ArrayList<>();
//        LocalDate selectedDate = LocalDate.parse(date);
//        LocalDateTime startOfDay = selectedDate.atStartOfDay();
//        LocalDateTime endOfDay = selectedDate.atTime(23, 59, 59);
//
//        // Get booked appointments for this doctor on this date
//        List<Appointment> bookedAppointments = appointmentRepository.findByDoctor(doctorRepository.findById(doctorId).orElse(null))
//                .stream()
//                .filter(a -> a.getAppointmentDateTime().toLocalDate().equals(selectedDate) &&
//                        !a.getStatus().equals("CANCELLED"))
//                .toList();
//
//        Set<String> bookedSlots = bookedAppointments.stream()
//                .map(a -> a.getAppointmentDateTime().format(DateTimeFormatter.ofPattern("HH:mm")))
//                .collect(Collectors.toSet());
//
//        // Generate time slots from 9 AM to 5 PM (30-minute intervals)
//        LocalDateTime slot = startOfDay.withHour(9).withMinute(0);
//        while(slot.isBefore(endOfDay.withHour(17))) {
//            String timeSlot = slot.format(DateTimeFormatter.ofPattern("HH:mm"));
//            if(!bookedSlots.contains(timeSlot)) {
//                // Format as 12-hour format for display
//                DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("hh:mm a");
//                slots.add(slot.format(displayFormatter));
//            }
//            slot = slot.plusMinutes(30);
//        }
//
//        return slots;
//    }
}