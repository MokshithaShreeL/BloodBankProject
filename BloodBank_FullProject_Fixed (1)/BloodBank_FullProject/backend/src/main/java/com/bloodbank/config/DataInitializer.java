package com.bloodbank.config;

import com.bloodbank.model.BloodBankCoordinator;
import com.bloodbank.model.Hospital;
import com.bloodbank.repository.CoordinatorRepo;
import com.bloodbank.repository.HospitalRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CoordinatorRepo coordinatorRepo;

    @Autowired
    private HospitalRepo hospitalRepo;

    @Override
    public void run(String... args) {
        // Seed default coordinator
        if (!coordinatorRepo.existsByUsername("coordinator")) {
            BloodBankCoordinator coord = new BloodBankCoordinator();
            coord.setUsername("coordinator");
            coord.setPassword("coord123");
            coord.setName("Dr. John Smith");
            coord.setEmail("john@bloodbank.com");
            coord.setPhone("9876543210");
            coord.setJoiningDate(LocalDate.now().toString());
            coordinatorRepo.save(coord);
            System.out.println("✓ Default coordinator created: username=coordinator, password=coord123");
        }

        // Seed default hospital
        if (hospitalRepo.count() == 0) {
            Hospital hospital = new Hospital();
            hospital.setName("City Hospital");
            hospital.setContact("9876543210");
            hospital.setAddress("Main Road, City Center");
            hospital.setCoordinatorName("Dr. Smith");
            hospital.setCoordinatorContact("9876543211");
            hospital.setCoordinatorEmail("hospital@bloodbank.com");
            hospital.setCoordinatorPassword("hospital123");
            hospital.setBalance(0.0);
            hospitalRepo.save(hospital);
            System.out.println("✓ Default hospital created: email=hospital@bloodbank.com, password=hospital123");
        }

        System.out.println("✓ Super Admin: username=superadmin, password=admin123");
    }
}
