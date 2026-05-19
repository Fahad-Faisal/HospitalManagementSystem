package com.hms.model;

import com.hms.model.Billing;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity@Getter
@Setter
@Table(name = "payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "billing_id", nullable = false)
    private Billing billing;

    private Double amount;
    private String paymentMethod; // CASH, CARD, ONLINE
    private String transactionId;
    private LocalDateTime paymentDate;
    private String status; // SUCCESS, FAILED, PENDING

}