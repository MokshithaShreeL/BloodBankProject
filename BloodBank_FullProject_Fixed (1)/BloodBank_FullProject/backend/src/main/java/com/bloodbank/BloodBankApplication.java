package com.bloodbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BloodBankApplication {

    public static void main(String[] args) {
        SpringApplication.run(BloodBankApplication.class, args);

        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║ Blood Bank Management System Started    ║");
        System.out.println("║ Server running on: http://localhost:8070 ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }
}