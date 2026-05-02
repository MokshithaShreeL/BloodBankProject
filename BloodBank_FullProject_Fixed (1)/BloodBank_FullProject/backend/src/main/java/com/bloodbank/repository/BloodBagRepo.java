package com.bloodbank.repository;
import com.bloodbank.model.BloodBag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface BloodBagRepo extends JpaRepository<BloodBag, String> {
    List<BloodBag> findByBloodGroupAndStatus(String bloodGroup, String status);
    List<BloodBag> findByStatus(String status);
    List<BloodBag> findByDonorId(String donorId);
    List<BloodBag> findByCollectionDate(String date);
}
