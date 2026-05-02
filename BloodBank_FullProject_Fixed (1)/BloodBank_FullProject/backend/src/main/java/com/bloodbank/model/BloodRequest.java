package com.bloodbank.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "blood_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BloodRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer requestId;

    private Integer hospitalId;
    private String  hospitalName;
    private String  bloodGroup;
    private Integer quantity;
    private String  status;
    private String  dateTime;
    private Integer approvedUnits = 0;

    /**
     * emergencyLevel values: HIGH | MEDIUM | LOW
     *   HIGH   → within 2 hours
     *   MEDIUM → within 4 hours
     *   LOW    → within 8 hours
     */
    private String  emergencyLevel;
    private Integer requiredWithinHours;
    private String  requestTime;
    private String  requiredByTime;
    private String  issuedBags;
    private Double  totalCost = 0.0;
    private String  invoiceNumber;
}