package com.bloodbank.controller;

import com.bloodbank.service.BloodBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood-bags")
@CrossOrigin(origins = "*")
public class BloodBagController {

    @Autowired
    private BloodBankService service;

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAllBloodBags());
    }

    @GetMapping("/today")
    public ResponseEntity<?> getToday() {
        String today = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        return ResponseEntity.ok(service.getBloodBagsByDate(today));
    }

    @GetMapping("/date-range")
    public ResponseEntity<?> getByDateRange(@RequestParam String startDate, @RequestParam String endDate) {
        return ResponseEntity.ok(service.getDonationsByDateRange(startDate, endDate));
    }
}
