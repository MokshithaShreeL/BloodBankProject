package com.bloodbank.repository;
import com.bloodbank.model.BloodBankCoordinator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface CoordinatorRepo extends JpaRepository<BloodBankCoordinator, Integer> {
    Optional<BloodBankCoordinator> findByUsernameAndPassword(String username, String password);
    boolean existsByUsername(String username);
}
