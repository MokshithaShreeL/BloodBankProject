package com.bloodbank.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "blood_bags")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BloodBag {

    @Id
    private String bagId;

    private String bloodGroup;
    private String collectionDate;
    private String expiryDate;
    private String donorId;
    private String donorName;
    private String status;
    private String storageLocation;
    private Double volume;
    private String issuedTo;
    private String issuedDate;
    private Double sellingPrice;
}
