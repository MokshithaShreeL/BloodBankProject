package com.bloodbank.controller;

import com.bloodbank.service.BloodBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
@CrossOrigin(origins = "*")
public class StockController {

    @Autowired
    private BloodBankService service;

    @GetMapping
    public ResponseEntity<?> getStock() {
        return ResponseEntity.ok(service.getStock());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        return ResponseEntity.ok(service.getDashboardStats());
    }

    @GetMapping("/urgency")
    public ResponseEntity<?> getUrgency() {
        return ResponseEntity.ok(service.getUrgencyDashboard());
    }
}
