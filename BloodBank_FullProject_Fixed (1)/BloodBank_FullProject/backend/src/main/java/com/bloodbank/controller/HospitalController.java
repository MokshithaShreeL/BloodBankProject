package com.bloodbank.controller;

import com.bloodbank.service.BloodBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/hospitals")
@CrossOrigin(origins = "*")
public class HospitalController {

    @Autowired
    private BloodBankService service;

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.addHospital(body));
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAllHospitals());
    }
}
