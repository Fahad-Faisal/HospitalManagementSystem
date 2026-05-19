package com.hms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "prescription")@Getter
@Setter
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "treatment_id", nullable = false)
    private Treatment treatment;

    // Direct references to Patient and Doctor for easier access
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false, length = 200)
    private String medicineName;

    @Column(length = 100)
    private String dosage;

    @Column(length = 100)
    private String frequency;

    private Integer duration; // in days

    @Column(length = 500)
    private String instructions;

    @Column(length = 500)
    private String additionalNotes;

    private LocalDateTime prescriptionDate;

    @Column(length = 50)
    private String prescriptionNumber;

    @Column(length = 20)
    private String status; // ACTIVE, EXPIRED, CANCELLED

    private Integer refillCount;

    @Column(length = 100)
    private String dispensingInstructions;

}