package com.hms.repository;


import com.hms.model.Billing;
import com.hms.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BillingRepository extends JpaRepository<Billing, Long> {
    List<Billing> findByPatient(Patient patient);
    List<Billing> findByStatus(String status);
    List<Billing> findByBillDateBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT SUM(b.netAmount) FROM Billing b WHERE b.billDate BETWEEN :start AND :end")
    Double getRevenueBetweenDates(LocalDateTime start, LocalDateTime end);
}