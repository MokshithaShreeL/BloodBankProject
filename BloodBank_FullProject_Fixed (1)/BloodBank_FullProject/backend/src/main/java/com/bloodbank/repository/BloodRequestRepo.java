package com.bloodbank.repository;
import com.bloodbank.model.BloodRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface BloodRequestRepo extends JpaRepository<BloodRequest, Integer> {
    List<BloodRequest> findByStatus(String status);
    List<BloodRequest> findByHospitalId(Integer hospitalId);
    List<BloodRequest> findByStatusIn(List<String> statuses);
}
