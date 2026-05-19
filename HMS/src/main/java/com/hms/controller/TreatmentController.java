package com.hms.controller;


import com.hms.model.Appointment;
import com.hms.model.Prescription;
import com.hms.model.Treatment;
import com.hms.repository.AppointmentRepository;
import com.hms.repository.PrescriptionRepository;
import com.hms.repository.TreatmentRepository;
import com.hms.service.TreatmentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/treatment")
public class TreatmentController {

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private TreatmentService treatmentService;

    // View all treatments (Admin)
    @GetMapping("/admin/all")
    public String viewAllTreatments(Model model) {
        List<Treatment> treatments = treatmentRepository.findAll();
        model.addAttribute("treatments", treatments);
        return "admin/treatments";
    }

    // View treatments for a specific patient
    @GetMapping("/patient/{patientId}")
    public String viewPatientTreatments(@PathVariable Long patientId, Model model, HttpSession session) {
        Long loggedPatientId = (Long) session.getAttribute("userId");
        if (!loggedPatientId.equals(patientId)) {
            return "redirect:/patient/dashboard";
        }

        List<Treatment> treatments = treatmentRepository.findByPatientId(patientId);
        model.addAttribute("treatments", treatments);
        return "patient/medical-history";
    }

    // View treatments for a specific doctor
    @GetMapping("/doctor/{doctorId}")
    public String viewDoctorTreatments(@PathVariable Long doctorId, Model model, HttpSession session) {
        Long loggedDoctorId = (Long) session.getAttribute("userId");
        if (!loggedDoctorId.equals(doctorId)) {
            return "redirect:/doctor/dashboard";
        }

        List<Treatment> treatments = treatmentRepository.findByDoctorId(doctorId);
        model.addAttribute("treatments", treatments);
        return "doctor/treatments";
    }

    // Add new treatment for an appointment
    @GetMapping("/add/{appointmentId}")
    public String showAddTreatmentForm(@PathVariable Long appointmentId, Model model, HttpSession session) {
        Appointment appointment = appointmentRepository.findById(appointmentId).orElse(null);

        if (appointment == null) {
            return "redirect:/doctor/dashboard";
        }

        // Check if treatment already exists
        if (appointment.getTreatment() != null) {
            return "redirect:/treatment/view/" + appointment.getTreatment().getId();
        }

        model.addAttribute("appointment", appointment);
        model.addAttribute("treatment", new Treatment());
        return "doctor/add-treatment";
    }

    @PostMapping("/add")
    public String addTreatment(@RequestParam Long appointmentId,
                               @RequestParam String diagnosis,
                               @RequestParam String symptoms,
                               @RequestParam String treatmentPlan,
                               @RequestParam(required = false) String notes,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Long doctorId = (Long) session.getAttribute("userId");

        try {
            Treatment treatment = treatmentService.createTreatment(appointmentId, doctorId, diagnosis, symptoms, treatmentPlan, notes);
            redirectAttributes.addFlashAttribute("success", "Treatment added successfully!");
            return "redirect:/treatment/view/" + treatment.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/treatment/add/" + appointmentId;
        }
    }

    // View specific treatment details
    @GetMapping("/view/{id}")
    public String viewTreatment(@PathVariable Long id, Model model, HttpSession session) {
        Treatment treatment = treatmentRepository.findById(id).orElse(null);

        if (treatment == null) {
            return "redirect:/dashboard";
        }

        List<Prescription> prescriptions = prescriptionRepository.findByTreatment(treatment);
        model.addAttribute("treatment", treatment);
        model.addAttribute("prescriptions", prescriptions);

        String userType = (String) session.getAttribute("userType");
        return userType + "/view-treatment";
    }

    // Update treatment
    @GetMapping("/edit/{id}")
    public String showEditTreatmentForm(@PathVariable Long id, Model model, HttpSession session) {
        Treatment treatment = treatmentRepository.findById(id).orElse(null);

        if (treatment == null) {
            return "redirect:/doctor/dashboard";
        }

        model.addAttribute("treatment", treatment);
        return "doctor/edit-treatment";
    }

    @PostMapping("/edit/{id}")
    public String updateTreatment(@PathVariable Long id,
                                  @RequestParam String diagnosis,
                                  @RequestParam String symptoms,
                                  @RequestParam String treatmentPlan,
                                  @RequestParam(required = false) String notes,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        try {
            treatmentService.updateTreatment(id, diagnosis, symptoms, treatmentPlan, notes);
            redirectAttributes.addFlashAttribute("success", "Treatment updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/treatment/view/" + id;
    }

    // Add prescription to treatment
    @GetMapping("/prescription/add/{treatmentId}")
    public String showAddPrescriptionForm(@PathVariable Long treatmentId, Model model, HttpSession session) {
        Treatment treatment = treatmentRepository.findById(treatmentId).orElse(null);

        if (treatment == null) {
            return "redirect:/doctor/dashboard";
        }

        model.addAttribute("treatment", treatment);
        model.addAttribute("prescription", new Prescription());
        return "doctor/add-prescription";
    }

    @PostMapping("/prescription/add")
    public String addPrescription(@RequestParam Long treatmentId,
                                  @RequestParam String medicineName,
                                  @RequestParam String dosage,
                                  @RequestParam String frequency,
                                  @RequestParam Integer duration,
                                  @RequestParam(required = false) String instructions,
                                  RedirectAttributes redirectAttributes) {
        try {
            treatmentService.addPrescription(treatmentId, medicineName, dosage, frequency, duration, instructions);
            redirectAttributes.addFlashAttribute("success", "Prescription added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/treatment/view/" + treatmentId;
    }

    // Edit prescription
    @GetMapping("/prescription/edit/{id}")
    public String showEditPrescriptionForm(@PathVariable Long id, Model model) {
        Prescription prescription = prescriptionRepository.findById(id).orElse(null);
        model.addAttribute("prescription", prescription);
        return "doctor/edit-prescription";
    }

    @PostMapping("/prescription/edit/{id}")
    public String updatePrescription(@PathVariable Long id,
                                     @RequestParam String medicineName,
                                     @RequestParam String dosage,
                                     @RequestParam String frequency,
                                     @RequestParam Integer duration,
                                     @RequestParam(required = false) String instructions,
                                     RedirectAttributes redirectAttributes) {
        try {
            treatmentService.updatePrescription(id, medicineName, dosage, frequency, duration, instructions);
            redirectAttributes.addFlashAttribute("success", "Prescription updated successfully!");
            Prescription prescription = prescriptionRepository.findById(id).orElse(null);
            if (prescription != null) {
                return "redirect:/treatment/view/" + prescription.getTreatment().getId();
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/doctor/dashboard";
    }

    // Delete prescription
    @GetMapping("/prescription/delete/{id}")
    public String deletePrescription(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Prescription prescription = prescriptionRepository.findById(id).orElse(null);
            Long treatmentId = prescription != null ? prescription.getTreatment().getId() : null;
            prescriptionRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Prescription deleted successfully!");
            if (treatmentId != null) {
                return "redirect:/treatment/view/" + treatmentId;
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete prescription!");
        }

        return "redirect:/doctor/dashboard";
    }

    // Get treatment statistics (Admin)
    @GetMapping("/statistics")
    @ResponseBody
    public Object getTreatmentStatistics() {
        return treatmentService.getTreatmentStatistics();
    }
}