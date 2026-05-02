package com.bloodbank.repository;

import com.bloodbank.model.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DonorRepo extends JpaRepository<Donor, Integer> {
    Optional<Donor> findByContact(String contact);
    List<Donor> findByBloodGroup(String bloodGroup);
    List<Donor> findByIsEligible(Boolean isEligible);
}
