package com.bloodbank.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    private String invoiceNumber;

    private Integer hospitalId;
    private String hospitalName;
    private String invoiceDate;
    private String items; // JSON string of items
    private Double subtotal = 0.0;
    private Double tax = 0.0;
    private Double totalAmount = 0.0;
    private String status = "PENDING";
}
