package com.bloodbank.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "donors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer donorId;

    @Column(nullable = false)
    private String name;

    private Integer age;
    private String gender;
    private String bloodGroup;

    @Column(unique = true)
    private String contact;

    private String address;
    private Double weight;
    private String lastDonationDate;
    private Boolean isEligible;
}
