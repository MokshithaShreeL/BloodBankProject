package com.bloodbank.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "hospitals")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer hospitalId;

    @Column(nullable = false)
    private String name;

    private String contact;
    private String address;
    private String coordinatorName;
    private String coordinatorContact;

    @Column(unique = true)
    private String coordinatorEmail;

    private String coordinatorPassword;
    private Double balance = 0.0;
}
