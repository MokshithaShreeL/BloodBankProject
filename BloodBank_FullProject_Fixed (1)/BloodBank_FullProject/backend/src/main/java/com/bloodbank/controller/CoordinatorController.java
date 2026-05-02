package com.bloodbank.controller;

import com.bloodbank.service.BloodBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/coordinators")
@CrossOrigin(origins = "*")
public class CoordinatorController {

    @Autowired
    private BloodBankService service;

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.addCoordinator(body));
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAllCoordinators());
    }
}
