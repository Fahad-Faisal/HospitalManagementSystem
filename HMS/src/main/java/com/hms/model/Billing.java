package com.hms.model;

import com.hms.model.Patient;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity@Getter
@Setter
@Table(name = "billing")
public class Billing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String billNumber;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    private Double consultationFee;
    private Double medicineFee;
    private Double labFee;
    private Double otherCharges;
    private Double totalAmount;
    private Double tax;
    private Double discount;
    private Double netAmount;

    private LocalDateTime billDate;
    private String status; // PENDING, PAID, PARTIALLY_PAID

    @OneToOne(mappedBy = "billing", cascade = CascadeType.ALL)
    private Payment payment;

}