package com.bloodbank.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "coordinators")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BloodBankCoordinator {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(unique = true, nullable = false)
    private String username;

    private String password;
    private String name;
    private String email;
    private String phone;
    private String joiningDate;
}
