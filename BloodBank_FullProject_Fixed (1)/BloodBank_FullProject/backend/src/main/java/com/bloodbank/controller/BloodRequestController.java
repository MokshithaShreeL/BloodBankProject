package com.bloodbank.controller;

import com.bloodbank.service.BloodBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class BloodRequestController {

    @Autowired
    private BloodBankService service;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.createRequest(body));
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAllRequests());
    }

    @GetMapping("/hospital/{hospitalId}")
    public ResponseEntity<?> getByHospital(@PathVariable Integer hospitalId) {
        return ResponseEntity.ok(service.getRequestsByHospital(hospitalId));
    }

    @PostMapping("/{requestId}/process")
    public ResponseEntity<?> process(@PathVariable Integer requestId,
                                     @RequestBody Map<String, Object> body) {
        String action = (String) body.get("action");
        Integer units = body.containsKey("units") ? Integer.parseInt(body.get("units").toString()) : null;
        return ResponseEntity.ok(service.processRequest(requestId, action, units));
    }
}
