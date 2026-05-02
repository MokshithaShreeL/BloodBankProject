package com.bloodbank.controller;

import com.bloodbank.service.BloodBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private BloodBankService service;

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.adminLogin(body.get("username"), body.get("password")));
    }

    @PostMapping("/coordinator/login")
    public ResponseEntity<?> coordinatorLogin(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.coordinatorLogin(body.get("username"), body.get("password")));
    }

    @PostMapping("/hospital/login")
    public ResponseEntity<?> hospitalLogin(@RequestBody Map<String, Object> body) {
        Integer hospitalId = Integer.parseInt(body.get("hospitalId").toString());
        String email = (String) body.get("email");
        String password = (String) body.get("password");
        return ResponseEntity.ok(service.hospitalLogin(hospitalId, email, password));
    }
}
