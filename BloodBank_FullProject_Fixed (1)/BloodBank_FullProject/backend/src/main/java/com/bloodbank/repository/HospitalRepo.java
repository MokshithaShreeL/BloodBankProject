package com.bloodbank.repository;
import com.bloodbank.model.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface HospitalRepo extends JpaRepository<Hospital, Integer> {
    Optional<Hospital> findByCoordinatorEmailAndCoordinatorPasswordAndHospitalId(String email, String password, Integer hospitalId);
    boolean existsByAddress(String address);
    Optional<Hospital> findByCoordinatorEmail(String email);
}
