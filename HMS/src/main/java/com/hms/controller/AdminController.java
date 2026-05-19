package com.hms.controller;//package com.hms.controller;

import com.hms.model.*;
import com.hms.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//import com.hms.model.*;
//import com.hms.repository.*;
//import jakarta.servlet.http.HttpSession;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Controller
//@RequestMapping("/admin")
//public class AdminController {
//
//    @Autowired
//    private PatientRepository patientRepository;
//
//    @Autowired
//    private DoctorRepository doctorRepository;
//
//    @Autowired
//    private AppointmentRepository appointmentRepository;
//
//    @Autowired
//    private BillingRepository billingRepository;
//
//    @Autowired
//    private TreatmentRepository treatmentRepository;
//
//    @Autowired
//    private PaymentRepository paymentRepository;
//
//    @GetMapping("/dashboard")
//    public String dashboard(Model model) {
//        long totalPatients = patientRepository.count();
//        long totalDoctors = doctorRepository.count();
//        long totalAppointments = appointmentRepository.count();
//
//        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0);
//        Double monthlyRevenue = billingRepository.getRevenueBetweenDates(startOfMonth, LocalDateTime.now());
//
//        model.addAttribute("totalPatients", totalPatients);
//        model.addAttribute("totalDoctors", totalDoctors);
//        model.addAttribute("totalAppointments", totalAppointments);
//        model.addAttribute("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : 0);
//
//        return "admin/dashboard";
//    }
//
//    // Patient Management
//    @GetMapping("/patients")
//    public String listPatients(Model model) {
//        List<Patient> patients = patientRepository.findAll();
//        model.addAttribute("patients", patients);
//        return "admin/patients";
//    }
//
//    @GetMapping("/patients/add")
//    public String addPatientForm(Model model) {
//        model.addAttribute("patient", new Patient());
//        return "admin/add-patient";
//    }
//
//    @PostMapping("/patients/add")
//    public String addPatient(@ModelAttribute Patient patient) {
//        // Generate patient ID
//        patient.setPatientId("PAT" + System.currentTimeMillis());
//        patientRepository.save(patient);
//        return "redirect:/admin/patients";
//    }
//
//    @GetMapping("/patients/edit/{id}")
//    public String editPatientForm(@PathVariable Long id, Model model) {
//        Patient patient = patientRepository.findById(id).orElse(null);
//        model.addAttribute("patient", patient);
//        return "admin/edit-patient";
//    }
//
//    @PostMapping("/patients/edit/{id}")
//    public String editPatient(@PathVariable Long id, @ModelAttribute Patient patientDetails) {
//        Patient patient = patientRepository.findById(id).orElse(null);
//        if (patient != null) {
//            patient.setName(patientDetails.getName());
//            patient.setEmail(patientDetails.getEmail());
//            patient.setPhone(patientDetails.getPhone());
//            patient.setAddress(patientDetails.getAddress());
//            patientRepository.save(patient);
//        }
//        return "redirect:/admin/patients";
//    }
//
//    @GetMapping("/patients/delete/{id}")
//    public String deletePatient(@PathVariable Long id) {
//        patientRepository.deleteById(id);
//        return "redirect:/admin/patients";
//    }
//
//    // Doctor Management
//    @GetMapping("/doctors")
//    public String listDoctors(Model model) {
//        List<Doctor> doctors = doctorRepository.findAll();
//        model.addAttribute("doctors", doctors);
//        return "admin/doctors";
//    }
//
//    @GetMapping("/doctors/add")
//    public String addDoctorForm(Model model) {
//        model.addAttribute("doctor", new Doctor());
//        return "admin/add-doctor";
//    }
//
//    @PostMapping("/doctors/add")
//    public String addDoctor(@ModelAttribute Doctor doctor) {
//        doctor.setDoctorId("DOC" + System.currentTimeMillis());
//        doctorRepository.save(doctor);
//        return "redirect:/admin/doctors";
//    }
//
//    @GetMapping("/doctors/edit/{id}")
//    public String editDoctorForm(@PathVariable Long id, Model model) {
//        Doctor doctor = doctorRepository.findById(id).orElse(null);
//        model.addAttribute("doctor", doctor);
//        return "admin/edit-doctor";
//    }
//
//    @PostMapping("/doctors/edit/{id}")
//    public String editDoctor(@PathVariable Long id, @ModelAttribute Doctor doctorDetails) {
//        Doctor doctor = doctorRepository.findById(id).orElse(null);
//        if (doctor != null) {
//            doctor.setName(doctorDetails.getName());
//            doctor.setEmail(doctorDetails.getEmail());
//            doctor.setPhone(doctorDetails.getPhone());
//            doctor.setSpecialization(doctorDetails.getSpecialization());
//            doctorRepository.save(doctor);
//        }
//        return "redirect:/admin/doctors";
//    }
//
//    @GetMapping("/doctors/delete/{id}")
//    public String deleteDoctor(@PathVariable Long id) {
//        doctorRepository.deleteById(id);
//        return "redirect:/admin/doctors";
//    }
//
//    // Billing Management
//    @GetMapping("/bills")
//    public String listBills(Model model) {
//        List<Billing> bills = billingRepository.findAll();
//        model.addAttribute("bills", bills);
//        return "admin/bills";
//    }
//
//    @GetMapping("/bills/add")
//    public String addBillForm(Model model) {
//        List<Patient> patients = patientRepository.findAll();
//        model.addAttribute("patients", patients);
//        model.addAttribute("bill", new Billing());
//        return "admin/add-bill";
//    }
//
//    @PostMapping("/bills/add")
//    public String addBill(@ModelAttribute Billing bill, @RequestParam Long patientId) {
//       Patient patient = patientRepository.findById(patientId).orElse(null);
//        bill.setPatient(patient);
//        bill.setBillNumber("BILL" + System.currentTimeMillis());
//        bill.setBillDate(LocalDateTime.now());
//
//        // Calculate totals
//        double total = (bill.getConsultationFee() != null ? bill.getConsultationFee() : 0) +
//                (bill.getMedicineFee() != null ? bill.getMedicineFee() : 0) +
//                (bill.getLabFee() != null ? bill.getLabFee() : 0) +
//                (bill.getOtherCharges() != null ? bill.getOtherCharges() : 0);
//        bill.setTotalAmount(total);
//
//        double netAmount = total + (bill.getTax() != null ? bill.getTax() : 0) - (bill.getDiscount() != null ? bill.getDiscount() : 0);
//        bill.setNetAmount(netAmount);
//        bill.setStatus("PENDING");
//
//        billingRepository.save(bill);
//        return "redirect:/admin/bills";
//    }
//
//    // Analytics
//    @GetMapping("/analytics")
//    public String analytics(Model model) {
//        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0);
//        LocalDateTime endOfMonth = LocalDateTime.now();
//
//        Double monthlyRevenue = billingRepository.getRevenueBetweenDates(startOfMonth, endOfMonth);
//        long totalAppointments = appointmentRepository.count();
//        long completedTreatments = treatmentRepository.count();
//
//        // Appointment status distribution
//        Map<String, Long> appointmentStatus = new HashMap<>();
//        appointmentStatus.put("SCHEDULED", appointmentRepository.findByStatus("SCHEDULED").stream().count());
//        appointmentStatus.put("COMPLETED", appointmentRepository.findByStatus("COMPLETED").stream().count());
//        appointmentStatus.put("CANCELLED", appointmentRepository.findByStatus("CANCELLED").stream().count());
//
//        model.addAttribute("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : 0);
//        model.addAttribute("totalAppointments", totalAppointments);
//        model.addAttribute("completedTreatments", completedTreatments);
//        model.addAttribute("appointmentStatus", appointmentStatus);
//
//        return "admin/analytics";
//    }
//
//
//
//
//
//    //new addded
//
//
//
//    @GetMapping("/appointment/{id}")
//    @ResponseBody
//    public Map<String, Object> getAppointment(@PathVariable Long id) {
//        Appointment appt = appointmentRepository.findById(id).orElse(null);
//        Map<String, Object> result = new HashMap<>();
//        result.put("id", appt.getId());
//        result.put("patientName", appt.getPatient().getName());
//        result.put("doctorName", appt.getDoctor().getName());
//        result.put("dateTime", appt.getAppointmentDateTime().toString().replace("T", " "));
//        result.put("reason", appt.getReason());
//        result.put("status", appt.getStatus());
//        result.put("treatmentId", appt.getTreatment() != null ? appt.getTreatment().getId() : null);
//        return result;
//    }
//
//    @PostMapping("/appointment/update/{id}")
//    public String updateAppointment(@PathVariable Long id, @RequestParam String dateTime, @RequestParam String status, @RequestParam String reason) {
//        Appointment appt = appointmentRepository.findById(id).orElse(null);
//        if(appt != null) {
//            appt.setAppointmentDateTime(LocalDateTime.parse(dateTime.replace(" ", "T")));
//            appt.setStatus(status);
//            appt.setReason(reason);
//            appointmentRepository.save(appt);
//        }
//        return "redirect:/admin/appointments";
//    }
//
//    @GetMapping("/appointment/delete/{id}")
//    public String deleteAppointment(@PathVariable Long id) {
//        appointmentRepository.deleteById(id);
//        return "redirect:/admin/appointments";
//    }
//
//    @GetMapping("/bill/{id}")
//    @ResponseBody
//    public Map<String, Object> getBill(@PathVariable Long id) {
//        Billing bill = billingRepository.findById(id).orElse(null);
//        Map<String, Object> result = new HashMap<>();
//        result.put("id", bill.getId());
//        result.put("billNumber", bill.getBillNumber());
//        result.put("patientName", bill.getPatient().getName());
//        result.put("billDate", bill.getBillDate().toString());
//        result.put("consultationFee", bill.getConsultationFee());
//        result.put("medicineFee", bill.getMedicineFee());
//        result.put("labFee", bill.getLabFee());
//        result.put("otherCharges", bill.getOtherCharges());
//        result.put("totalAmount", bill.getTotalAmount());
//        result.put("discount", bill.getDiscount());
//        result.put("tax", bill.getTax());
//        result.put("netAmount", bill.getNetAmount());
//        result.put("status", bill.getStatus());
//        return result;
//    }
//
//    @PostMapping("/bill/pay/{id}")
//    public String processPayment(@PathVariable Long id, @RequestParam Double amount, @RequestParam String paymentMethod, @RequestParam(required=false) String transactionId) {
//        Billing bill = billingRepository.findById(id).orElse(null);
//        if(bill != null) {
//            Payment payment = new Payment();
//            payment.setBilling(bill);
//            payment.setAmount(amount);
//            payment.setPaymentMethod(paymentMethod);
//            payment.setTransactionId(transactionId);
//            payment.setPaymentDate(LocalDateTime.now());
//            payment.setStatus("SUCCESS");
//            paymentRepository.save(payment);
//
//            bill.setStatus("PAID");
//            billingRepository.save(bill);
//        }
//        return "redirect:/admin/bills";
//    }
//

//
//    @GetMapping("/treatment/{id}")
//    @ResponseBody
//    public Map<String, Object> getTreatment(@PathVariable Long id) {
//        Treatment treatment = treatmentRepository.findById(id).orElse(null);
//        Map<String, Object> result = new HashMap<>();
//        result.put("id", treatment.getId());
//        result.put("patientName", treatment.getPatient().getName());
//        result.put("patientId", treatment.getPatient().getPatientId());
//        result.put("doctorName", treatment.getDoctor().getName());
//        result.put("specialization", treatment.getDoctor().getSpecialization());
//        result.put("treatmentDate", treatment.getTreatmentDate().toString());
//        result.put("diagnosis", treatment.getDiagnosis());
//        result.put("symptoms", treatment.getSymptoms());
//        result.put("treatmentPlan", treatment.getTreatmentPlan());
//        result.put("notes", treatment.getNotes());
//
//        List<Map<String, Object>> prescriptions = new ArrayList<>();
//        for(Prescription p : treatment.getPrescriptions()) {
//            Map<String, Object> pres = new HashMap<>();
//            pres.put("medicineName", p.getMedicineName());
//            pres.put("dosage", p.getDosage());
//            pres.put("frequency", p.getFrequency());
//            pres.put("duration", p.getDuration());
//            prescriptions.add(pres);
//        }
//        result.put("prescriptions", prescriptions);
//        return result;
//    }
//
//    @GetMapping("/treatment/delete/{id}")
//    public String deleteTreatment(@PathVariable Long id) {
//        treatmentRepository.deleteById(id);
//        return "redirect:/admin/treatments";
//    }
//
//    // Report endpoints
//    @GetMapping("/report/revenue")
//    @ResponseBody
//    public Map<String, Object> getRevenueReport(@RequestParam String start, @RequestParam String end) {
//        LocalDateTime startDate = LocalDate.parse(start).atStartOfDay();
//        LocalDateTime endDate = LocalDate.parse(end).atTime(23, 59, 59);
//
//        List<Billing> bills = billingRepository.findByBillDateBetween(startDate, endDate);
//        double totalRevenue = bills.stream().mapToDouble(Billing::getNetAmount).sum();
//
//        List<Map<String, Object>> billList = new ArrayList<>();
//        for(Billing bill : bills) {
//            Map<String, Object> b = new HashMap<>();
//            b.put("billNumber", bill.getBillNumber());
//            b.put("patientName", bill.getPatient().getName());
//            b.put("date", bill.getBillDate().toLocalDate().toString());
//            b.put("amount", bill.getNetAmount());
//            b.put("status", bill.getStatus());
//            billList.add(b);
//        }
//
//        Map<String, Object> result = new HashMap<>();
//        result.put("totalRevenue", totalRevenue);
//        result.put("totalBills", bills.size());
//        result.put("averageBill", bills.isEmpty() ? 0 : totalRevenue / bills.size());
//        result.put("bills", billList);
//        return result;
//    }
//
//    @GetMapping("/patient/{id}")
//    @ResponseBody
//    public Map<String, Object> getPatient(@PathVariable Long id) {
//        Patient patient = patientRepository.findById(id).orElse(null);
//        Map<String, Object> result = new HashMap<>();
//        result.put("name", patient.getName());
//        result.put("phone", patient.getPhone());
//        result.put("email", patient.getEmail());
//        return result;
//    }
//}





import com.hms.model.*;
import com.hms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private BillingRepository billingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null || !session.getAttribute("userType").equals("admin")) {
            return "redirect:/login";
        }

        long totalPatients = patientRepository.count();
        long totalDoctors = doctorRepository.count();
        long totalAppointments = appointmentRepository.count();
        long completedTreatments = treatmentRepository.count();

        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0);
        Double monthlyRevenue = billingRepository.getRevenueBetweenDates(startOfMonth, LocalDateTime.now());

        long scheduledAppointments = appointmentRepository.findByStatus("SCHEDULED").size();
        long completedAppointments = appointmentRepository.findByStatus("COMPLETED").size();
        long cancelledAppointments = appointmentRepository.findByStatus("CANCELLED").size();

        List<Appointment> recentAppointments = appointmentRepository.findAll().stream()
                .limit(10)
                .toList();

        model.addAttribute("totalPatients", totalPatients);
        model.addAttribute("totalDoctors", totalDoctors);
        model.addAttribute("totalAppointments", totalAppointments);
        model.addAttribute("completedTreatments", completedTreatments);
        model.addAttribute("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : 0);
        model.addAttribute("scheduledAppointments", scheduledAppointments);
        model.addAttribute("completedAppointments", completedAppointments);
        model.addAttribute("cancelledAppointments", cancelledAppointments);
        model.addAttribute("recentAppointments", recentAppointments);

        return "admin/dashboard";
    }

    // Patient Management
    @GetMapping("/patients")
    public String listPatients(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null) return "redirect:/login";
        model.addAttribute("patients", patientRepository.findAll());
        return "admin/patients";
    }

    @GetMapping("/patients/add")
    public String addPatientForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "admin/add-patient";
    }

    @PostMapping("/patients/add")
    public String addPatient(@ModelAttribute Patient patient) {
        patient.setPatientId("PAT" + System.currentTimeMillis());
        if(patient.getPassword() == null || patient.getPassword().isEmpty()) {
            patient.setPassword("patient123");
        }
        patientRepository.save(patient);
        return "redirect:/admin/patients";
    }

    @GetMapping("/patients/edit/{id}")
    public String editPatientForm(@PathVariable Long id, Model model) {
        model.addAttribute("patient", patientRepository.findById(id).orElse(null));
        return "admin/edit-patient";
    }

    @PostMapping("/patients/edit/{id}")
    public String editPatient(@PathVariable Long id, @ModelAttribute Patient patientDetails) {
        Patient patient = patientRepository.findById(id).orElse(null);
        if(patient != null) {
            patient.setName(patientDetails.getName());
            patient.setEmail(patientDetails.getEmail());
            patient.setPhone(patientDetails.getPhone());
            patient.setAddress(patientDetails.getAddress());
            patientRepository.save(patient);
        }
        return "redirect:/admin/patients";
    }

    @GetMapping("/patients/delete/{id}")
    public String deletePatient(@PathVariable Long id) {
        patientRepository.deleteById(id);
        return "redirect:/admin/patients";
    }

    @GetMapping("/patient/{id}")
    @ResponseBody
    public Map<String, Object> getPatientJson(@PathVariable Long id) {
        Patient patient = patientRepository.findById(id).orElse(null);
        Map<String, Object> result = new HashMap<>();
        if(patient != null) {
            result.put("name", patient.getName());
            result.put("phone", patient.getPhone());
            result.put("email", patient.getEmail());
            result.put("patientId", patient.getPatientId());
        }
        return result;
    }

    // Doctor Management
    @GetMapping("/doctors")
    public String listDoctors(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null) return "redirect:/login";
        model.addAttribute("doctors", doctorRepository.findAll());
        return "admin/doctors";
    }

    @GetMapping("/doctors/add")
    public String addDoctorForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        return "admin/add-doctor";
    }

    @PostMapping("/doctors/add")
    public String addDoctor(@ModelAttribute Doctor doctor) {
        doctor.setDoctorId("DOC" + System.currentTimeMillis());
        if(doctor.getPassword() == null || doctor.getPassword().isEmpty()) {
            doctor.setPassword("doctor123");
        }
        doctorRepository.save(doctor);
        return "redirect:/admin/doctors";
    }

    @GetMapping("/doctors/edit/{id}")
    public String editDoctorForm(@PathVariable Long id, Model model) {
        model.addAttribute("doctor", doctorRepository.findById(id).orElse(null));
        return "admin/edit-doctor";
    }

    @PostMapping("/doctors/edit/{id}")
    public String editDoctor(@PathVariable Long id, @ModelAttribute Doctor doctorDetails) {
        Doctor doctor = doctorRepository.findById(id).orElse(null);
        if(doctor != null) {
            doctor.setName(doctorDetails.getName());
            doctor.setEmail(doctorDetails.getEmail());
            doctor.setPhone(doctorDetails.getPhone());
            doctor.setSpecialization(doctorDetails.getSpecialization());
            doctorRepository.save(doctor);
        }
        return "redirect:/admin/doctors";
    }

    @GetMapping("/doctors/delete/{id}")
    public String deleteDoctor(@PathVariable Long id) {
        doctorRepository.deleteById(id);
        return "redirect:/admin/doctors";
    }

    // Appointments Management
    @GetMapping("/appointments")
    public String listAppointments(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null) return "redirect:/login";
        model.addAttribute("appointments", appointmentRepository.findAll());
        return "admin/appointments";
    }

    @GetMapping("/appointment/{id}")
    @ResponseBody
    public Map<String, Object> getAppointment(@PathVariable Long id) {
        Appointment appt = appointmentRepository.findById(id).orElse(null);
        Map<String, Object> result = new HashMap<>();
        if(appt != null) {
            result.put("id", appt.getId());
            result.put("patientName", appt.getPatient().getName());
            result.put("doctorName", appt.getDoctor().getName());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            result.put("dateTime", appt.getAppointmentDateTime().format(formatter));
            result.put("reason", appt.getReason());
            result.put("status", appt.getStatus());
            result.put("treatmentId", appt.getTreatment() != null ? appt.getTreatment().getId() : null);
        }
        return result;
    }

    @PostMapping("/appointment/update/{id}")
    public String updateAppointment(@PathVariable Long id,
                                    @RequestParam String dateTime,
                                    @RequestParam String status,
                                    @RequestParam String reason) {
        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if(appt != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            appt.setAppointmentDateTime(LocalDateTime.parse(dateTime, formatter));
            appt.setStatus(status);
            appt.setReason(reason);
            appointmentRepository.save(appt);
        }
        return "redirect:/admin/appointments";
    }

    @GetMapping("/appointment/delete/{id}")
    public String deleteAppointment(@PathVariable Long id) {
        appointmentRepository.deleteById(id);
        return "redirect:/admin/appointments";
    }

    // Billing Management
    @GetMapping("/bills")
    public String listBills(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null) return "redirect:/login";
        model.addAttribute("bills", billingRepository.findAll());
        return "admin/bills";
    }

    @GetMapping("/bills/add")
    public String addBillForm(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null) return "redirect:/login";
        model.addAttribute("patients", patientRepository.findAll());
        model.addAttribute("bill", new Billing());
        return "admin/add-bill";
    }

    @PostMapping("/bills/add")
    public String addBill(@RequestParam Long patientId,
                          @RequestParam Double consultationFee,
                          @RequestParam Double medicineFee,
                          @RequestParam Double labFee,
                          @RequestParam Double otherCharges,
                          @RequestParam Double discount,
                          @RequestParam Double tax,
                          @RequestParam(required = false) String notes) {
        Patient patient = patientRepository.findById(patientId).orElse(null);
        if(patient != null) {
            Billing bill = new Billing();
            bill.setPatient(patient);
            bill.setBillNumber("BILL" + System.currentTimeMillis());
            bill.setBillDate(LocalDateTime.now());
            bill.setConsultationFee(consultationFee != null ? consultationFee : 0);
            bill.setMedicineFee(medicineFee != null ? medicineFee : 0);
            bill.setLabFee(labFee != null ? labFee : 0);
            bill.setOtherCharges(otherCharges != null ? otherCharges : 0);
            bill.setDiscount(discount != null ? discount : 0);
            bill.setTax(tax != null ? tax : 0);

            double total = bill.getConsultationFee() + bill.getMedicineFee() + bill.getLabFee() + bill.getOtherCharges();
            bill.setTotalAmount(total);
            double netAmount = total + (total * bill.getTax() / 100) - bill.getDiscount();
            bill.setNetAmount(netAmount);
            bill.setStatus("PENDING");

            billingRepository.save(bill);
        }
        return "redirect:/admin/bills";
    }

    @GetMapping("/bill/{id}")
    @ResponseBody
    public Map<String, Object> getBill(@PathVariable Long id) {
        Billing bill = billingRepository.findById(id).orElse(null);
        Map<String, Object> result = new HashMap<>();
        if(bill != null) {
            result.put("id", bill.getId());
            result.put("billNumber", bill.getBillNumber());
            result.put("patientName", bill.getPatient().getName());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            result.put("billDate", bill.getBillDate().format(formatter));
            result.put("consultationFee", bill.getConsultationFee());
            result.put("medicineFee", bill.getMedicineFee());
            result.put("labFee", bill.getLabFee());
            result.put("otherCharges", bill.getOtherCharges());
            result.put("totalAmount", bill.getTotalAmount());
            result.put("discount", bill.getDiscount());
            result.put("tax", bill.getTax());
            result.put("netAmount", bill.getNetAmount());
            result.put("status", bill.getStatus());
        }
        return result;
    }

    @PostMapping("/bill/pay/{id}")
    public String processPayment(@PathVariable Long id,
                                 @RequestParam Double amount,
                                 @RequestParam String paymentMethod,
                                 @RequestParam(required = false) String transactionId) {
        Billing bill = billingRepository.findById(id).orElse(null);
        if(bill != null) {
            Payment payment = new Payment();
            payment.setBilling(bill);
            payment.setAmount(amount);
            payment.setPaymentMethod(paymentMethod);
            payment.setTransactionId(transactionId);
            payment.setPaymentDate(LocalDateTime.now());
            payment.setStatus("SUCCESS");
            paymentRepository.save(payment);

            bill.setStatus("PAID");
            billingRepository.save(bill);
        }
        return "redirect:/admin/bills";
    }

    @GetMapping("/bills/delete/{id}")
    public String deleteBill(@PathVariable Long id) {
        billingRepository.deleteById(id);
        return "redirect:/admin/bills";
    }

    // Treatments Management
    @GetMapping("/treatments")
    public String listTreatments(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null) return "redirect:/login";
        model.addAttribute("treatments", treatmentRepository.findAll());
        return "admin/treatments";
    }

    @GetMapping("/treatment/{id}")
    @ResponseBody
    public Map<String, Object> getTreatment(@PathVariable Long id) {
        Treatment treatment = treatmentRepository.findById(id).orElse(null);
        Map<String, Object> result = new HashMap<>();
        if(treatment != null) {
            result.put("id", treatment.getId());
            result.put("patientName", treatment.getPatient().getName());
            result.put("patientId", treatment.getPatient().getPatientId());
            result.put("doctorName", treatment.getDoctor().getName());
            result.put("specialization", treatment.getDoctor().getSpecialization());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            result.put("treatmentDate", treatment.getTreatmentDate().format(formatter));
            result.put("diagnosis", treatment.getDiagnosis());
            result.put("symptoms", treatment.getSymptoms());
            result.put("treatmentPlan", treatment.getTreatmentPlan());
            result.put("notes", treatment.getNotes());

            List<Map<String, Object>> prescriptions = new ArrayList<>();
            for(Prescription p : treatment.getPrescriptions()) {
                Map<String, Object> pres = new HashMap<>();
                pres.put("medicineName", p.getMedicineName());
                pres.put("dosage", p.getDosage());
                pres.put("frequency", p.getFrequency());
                pres.put("duration", p.getDuration());
                prescriptions.add(pres);
            }
            result.put("prescriptions", prescriptions);
        }
        return result;
    }

    @GetMapping("/treatment/delete/{id}")
    public String deleteTreatment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Treatment treatment = treatmentRepository.findById(id).orElse(null);
            if(treatment != null) {
                // Delete associated prescriptions first
//                for(Prescription p : treatment.getPrescriptions()) {
//                    prescriptionRepository.delete(p);
//                }
                treatmentRepository.delete(treatment);
                redirectAttributes.addFlashAttribute("success", "Treatment deleted successfully!");
            }
        } catch(Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete treatment!");
        }
        return "redirect:/admin/treatments";
    }

    // Analytics & Reports
    @GetMapping("/analytics")
    public String analytics(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null) return "redirect:/login";

        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0);
        Double monthlyRevenue = billingRepository.getRevenueBetweenDates(startOfMonth, LocalDateTime.now());
        long totalAppointments = appointmentRepository.count();
        long completedTreatments = treatmentRepository.count();

        Map<String, Long> appointmentStatus = new HashMap<>();
        appointmentStatus.put("SCHEDULED", (long) appointmentRepository.findByStatus("SCHEDULED").size());
        appointmentStatus.put("COMPLETED", (long) appointmentRepository.findByStatus("COMPLETED").size());
        appointmentStatus.put("CANCELLED", (long) appointmentRepository.findByStatus("CANCELLED").size());

        model.addAttribute("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : 0);
        model.addAttribute("totalAppointments", totalAppointments);
        model.addAttribute("completedTreatments", completedTreatments);
        model.addAttribute("appointmentStatus", appointmentStatus);

        return "admin/analytics";
    }

    @GetMapping("/reports")
    public String reports(Model model, HttpSession session) {
        if(session.getAttribute("userType") == null) return "redirect:/login";
        model.addAttribute("doctors", doctorRepository.findAll());
        return "admin/reports";
    }

    @GetMapping("/report/revenue")
    @ResponseBody
    public Map<String, Object> getRevenueReport(@RequestParam String start, @RequestParam String end) {
        LocalDateTime startDate = LocalDate.parse(start).atStartOfDay();
        LocalDateTime endDate = LocalDate.parse(end).atTime(23, 59, 59);

        List<Billing> bills = billingRepository.findByBillDateBetween(startDate, endDate);
        double totalRevenue = bills.stream().mapToDouble(Billing::getNetAmount).sum();

        List<Map<String, Object>> billList = new ArrayList<>();
        for(Billing bill : bills) {
            Map<String, Object> b = new HashMap<>();
            b.put("billNumber", bill.getBillNumber());
            b.put("patientName", bill.getPatient().getName());
            b.put("date", bill.getBillDate().toLocalDate().toString());
            b.put("amount", bill.getNetAmount());
            b.put("status", bill.getStatus());
            billList.add(b);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalRevenue", totalRevenue);
        result.put("totalBills", bills.size());
        result.put("averageBill", bills.isEmpty() ? 0 : totalRevenue / bills.size());
        result.put("bills", billList);
        return result;
    }

    @GetMapping("/report/appointments")
    @ResponseBody
    public Map<String, Object> getAppointmentsReport(@RequestParam String start, @RequestParam String end, @RequestParam String doctorId) {
        LocalDateTime startDate = LocalDate.parse(start).atStartOfDay();
        LocalDateTime endDate = LocalDate.parse(end).atTime(23, 59, 59);

        List<Appointment> appointments = appointmentRepository.findByAppointmentDateTimeBetween(startDate, endDate);
        if(!"all".equals(doctorId)) {
            appointments = appointments.stream()
                    .filter(a -> a.getDoctor().getId().equals(Long.parseLong(doctorId)))
                    .toList();
        }

        long completed = appointments.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count();
        long cancelled = appointments.stream().filter(a -> "CANCELLED".equals(a.getStatus())).count();

        List<Map<String, Object>> apptList = new ArrayList<>();
        for(Appointment appt : appointments) {
            Map<String, Object> a = new HashMap<>();
            a.put("date", appt.getAppointmentDateTime().toLocalDate().toString());
            a.put("patient", appt.getPatient().getName());
            a.put("doctor", appt.getDoctor().getName());
            a.put("status", appt.getStatus());
            apptList.add(a);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", appointments.size());
        result.put("completed", completed);
        result.put("cancelled", cancelled);
        result.put("appointments", apptList);
        return result;
    }

    @GetMapping("/report/patients")
    @ResponseBody
    public Map<String, Object> getPatientsReport() {
        List<Patient> patients = patientRepository.findAll();
        long male = patients.stream().filter(p -> "Male".equals(p.getGender())).count();
        long female = patients.stream().filter(p -> "Female".equals(p.getGender())).count();

        List<Map<String, Object>> patientList = new ArrayList<>();
        for(Patient p : patients) {
            Map<String, Object> patient = new HashMap<>();
            patient.put("id", p.getPatientId());
            patient.put("name", p.getName());
            patient.put("email", p.getEmail());
            patient.put("phone", p.getPhone());
            patient.put("appointmentCount", appointmentRepository.findByPatient(p).size());
            patientList.add(patient);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", patients.size());
        result.put("male", male);
        result.put("female", female);
        result.put("patients", patientList);
        return result;
    }

    @GetMapping("/report/doctors")
    @ResponseBody
    public Map<String, Object> getDoctorsReport() {
        List<Doctor> doctors = doctorRepository.findAll();
        List<Map<String, Object>> doctorList = new ArrayList<>();

        for(Doctor d : doctors) {
            List<Appointment> appointments = appointmentRepository.findByDoctor(d);
            long total = appointments.size();
            long completed = appointments.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count();
            long cancelled = appointments.stream().filter(a -> "CANCELLED".equals(a.getStatus())).count();
            double completionRate = total > 0 ? (completed * 100.0 / total) : 0;

            Map<String, Object> doctor = new HashMap<>();
            doctor.put("name", d.getName());
            doctor.put("specialization", d.getSpecialization());
            doctor.put("totalAppointments", total);
            doctor.put("completed", completed);
            doctor.put("cancelled", cancelled);
            doctor.put("completionRate", Math.round(completionRate * 100.0) / 100.0);
            doctorList.add(doctor);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("doctors", doctorList);
        return result;
    }
    @PostMapping("/bill/update/{id}")
    public String updateBill(@PathVariable Long id,
                             @RequestParam Double consultationFee,
                             @RequestParam Double medicineFee,
                             @RequestParam Double labFee,
                             @RequestParam Double otherCharges,
                             @RequestParam Double discount,
                             @RequestParam Double tax) {
        Billing bill = billingRepository.findById(id).orElse(null);
        if(bill != null) {
            bill.setConsultationFee(consultationFee);
            bill.setMedicineFee(medicineFee);
            bill.setLabFee(labFee);
            bill.setOtherCharges(otherCharges);
            bill.setDiscount(discount);
            bill.setTax(tax);

            double total = consultationFee + medicineFee + labFee + otherCharges;
            bill.setTotalAmount(total);
            double netAmount = total - discount + (total * tax / 100);
            bill.setNetAmount(netAmount);
            billingRepository.save(bill);
        }
        return "redirect:/admin/bills";
    }



    @PostMapping("/treatment/update/{id}")
    public String updateTreatment(@PathVariable Long id,
                                  @RequestParam String diagnosis,
                                  @RequestParam String symptoms,
                                  @RequestParam String treatmentPlan,
                                  @RequestParam(required = false) String notes) {
        Treatment treatment = treatmentRepository.findById(id).orElse(null);
        if(treatment != null) {
            treatment.setDiagnosis(diagnosis);
            treatment.setSymptoms(symptoms);
            treatment.setTreatmentPlan(treatmentPlan);
            treatment.setNotes(notes);
            treatmentRepository.save(treatment);
        }
        return "redirect:/admin/treatments";
    }

    @PostMapping("/prescription/add")
    public String addPrescription(@RequestParam Long treatmentId,
                                  @RequestParam String medicineName,
                                  @RequestParam String dosage,
                                  @RequestParam String frequency,
                                  @RequestParam Integer duration,
                                  @RequestParam(required = false) String instructions) {
        Treatment treatment = treatmentRepository.findById(treatmentId).orElse(null);
        if(treatment != null) {
            Prescription prescription = new Prescription();
            prescription.setTreatment(treatment);
            prescription.setMedicineName(medicineName);
            prescription.setDosage(dosage);
            prescription.setFrequency(frequency);
            prescription.setDuration(duration);
            prescription.setInstructions(instructions);
            prescriptionRepository.save(prescription);
        }
        return "redirect:/admin/treatments";
    }

    @GetMapping("/prescription/delete/{id}")
    public String deletePrescription(@PathVariable Long id) {
        prescriptionRepository.deleteById(id);
        return "redirect:/admin/treatments";
    }
}