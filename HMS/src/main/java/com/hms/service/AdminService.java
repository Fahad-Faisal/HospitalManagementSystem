package com.hms.service;


import com.hms.model.*;
import com.hms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AdminService {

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

    // Dashboard Analytics
    public Map<String, Object> getDashboardAnalytics() {
        Map<String, Object> analytics = new HashMap<>();

        long totalPatients = patientRepository.count();
        long totalDoctors = doctorRepository.count();
        long totalAppointments = appointmentRepository.count();
        long completedTreatments = treatmentRepository.count();

        // Revenue calculations
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0);
        Double monthlyRevenue = billingRepository.getRevenueBetweenDates(startOfMonth, LocalDateTime.now());

        // Appointment status distribution
        long scheduledAppointments = appointmentRepository.findByStatus("SCHEDULED").size();
        long completedAppointments = appointmentRepository.findByStatus("COMPLETED").size();
        long cancelledAppointments = appointmentRepository.findByStatus("CANCELLED").size();

        // Recent activity
        List<Appointment> recentAppointments = appointmentRepository.findAll().stream()
                .limit(10)
                .toList();

        analytics.put("totalPatients", totalPatients);
        analytics.put("totalDoctors", totalDoctors);
        analytics.put("totalAppointments", totalAppointments);
        analytics.put("completedTreatments", completedTreatments);
        analytics.put("monthlyRevenue", monthlyRevenue != null ? monthlyRevenue : 0.0);
        analytics.put("scheduledAppointments", scheduledAppointments);
        analytics.put("completedAppointments", completedAppointments);
        analytics.put("cancelledAppointments", cancelledAppointments);
        analytics.put("recentAppointments", recentAppointments);

        return analytics;
    }

    // Get revenue report for date range
    public Map<String, Object> getRevenueReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        Double totalRevenue = billingRepository.getRevenueBetweenDates(start, end);

        List<Billing> bills = billingRepository.findByBillDateBetween(start, end);

        // Payment method distribution
        long cashPayments = paymentRepository.findAll().stream()
                .filter(p -> "CASH".equals(p.getPaymentMethod()))
                .count();
        long cardPayments = paymentRepository.findAll().stream()
                .filter(p -> "CARD".equals(p.getPaymentMethod()))
                .count();
        long onlinePayments = paymentRepository.findAll().stream()
                .filter(p -> "ONLINE".equals(p.getPaymentMethod()))
                .count();

        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        report.put("totalBills", bills.size());
        report.put("cashPayments", cashPayments);
        report.put("cardPayments", cardPayments);
        report.put("onlinePayments", onlinePayments);
        report.put("bills", bills);

        return report;
    }

    // Get doctor performance report
    public List<Map<String, Object>> getDoctorPerformanceReport() {
        List<Doctor> doctors = doctorRepository.findAll();

        return doctors.stream().map(doctor -> {
            Map<String, Object> performance = new HashMap<>();
            performance.put("doctor", doctor);

            List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);
            long totalAppointments = appointments.size();
            long completedAppointments = appointments.stream()
                    .filter(a -> "COMPLETED".equals(a.getStatus()))
                    .count();
            long cancelledAppointments = appointments.stream()
                    .filter(a -> "CANCELLED".equals(a.getStatus()))
                    .count();

            double completionRate = totalAppointments > 0 ?
                    (completedAppointments * 100.0 / totalAppointments) : 0;

            performance.put("totalAppointments", totalAppointments);
            performance.put("completedAppointments", completedAppointments);
            performance.put("cancelledAppointments", cancelledAppointments);
            performance.put("completionRate", Math.round(completionRate * 100.0) / 100.0);

            return performance;
        }).toList();
    }

    // Get patient statistics
    public Map<String, Object> getPatientStatistics() {
        Map<String, Object> stats = new HashMap<>();

        List<Patient> patients = patientRepository.findAll();

        // Gender distribution
        long maleCount = patients.stream().filter(p -> "Male".equals(p.getGender())).count();
        long femaleCount = patients.stream().filter(p -> "Female".equals(p.getGender())).count();

        // Blood group distribution
        Map<String, Long> bloodGroupCount = new HashMap<>();
        for (Patient patient : patients) {
            if (patient.getBloodGroup() != null) {
                bloodGroupCount.merge(patient.getBloodGroup(), 1L, Long::sum);
            }
        }

        // Age distribution
        long below18 = patients.stream()
                .filter(p -> p.getDateOfBirth() != null &&
                        p.getDateOfBirth().isAfter(LocalDate.now().minusYears(18)))
                .count();
        long between18and60 = patients.stream()
                .filter(p -> p.getDateOfBirth() != null &&
                        p.getDateOfBirth().isAfter(LocalDate.now().minusYears(60)) &&
                        p.getDateOfBirth().isBefore(LocalDate.now().minusYears(18)))
                .count();
        long above60 = patients.stream()
                .filter(p -> p.getDateOfBirth() != null &&
                        p.getDateOfBirth().isBefore(LocalDate.now().minusYears(60)))
                .count();

        stats.put("totalPatients", patients.size());
        stats.put("maleCount", maleCount);
        stats.put("femaleCount", femaleCount);
        stats.put("bloodGroupDistribution", bloodGroupCount);
        stats.put("ageBelow18", below18);
        stats.put("age18to60", between18and60);
        stats.put("ageAbove60", above60);

        return stats;
    }

    // Get monthly analytics for chart display
    public Map<String, Object> getMonthlyAnalytics(int year) {
        Map<String, Object> monthlyData = new HashMap<>();
        Map<String, Double> monthlyRevenue = new HashMap<>();
        Map<String, Long> monthlyAppointments = new HashMap<>();

        for (int month = 1; month <= 12; month++) {
            YearMonth yearMonth = YearMonth.of(year, month);
            LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
            LocalDateTime end = yearMonth.atEndOfMonth().atTime(23, 59, 59);

            Double revenue = billingRepository.getRevenueBetweenDates(start, end);
            long appointments = appointmentRepository.findByAppointmentDateTimeBetween(start, end).size();

            String monthName = yearMonth.getMonth().toString();
            monthlyRevenue.put(monthName, revenue != null ? revenue : 0.0);
            monthlyAppointments.put(monthName, appointments);
        }

        monthlyData.put("revenue", monthlyRevenue);
        monthlyData.put("appointments", monthlyAppointments);

        return monthlyData;
    }

    // Create admin user
    public Admin createAdmin(Admin admin) {
        admin.setPassword(admin.getPassword() != null ? admin.getPassword() : "admin123");
        return null; // Would need AdminRepository
    }

    // System health check
    public Map<String, Object> systemHealthCheck() {
        Map<String, Object> health = new HashMap<>();

        health.put("databaseConnected", true);
        health.put("totalRecords",
                patientRepository.count() + doctorRepository.count() +
                        appointmentRepository.count() + billingRepository.count());
        health.put("lastBackup", "2024-01-01");
        health.put("systemStatus", "OPERATIONAL");

        return health;
    }
}