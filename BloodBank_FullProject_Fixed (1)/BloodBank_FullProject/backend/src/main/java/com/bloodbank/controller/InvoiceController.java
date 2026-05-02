package com.bloodbank.controller;

import com.bloodbank.service.BloodBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = "*")
public class InvoiceController {

    @Autowired
    private BloodBankService service;

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(service.getAllInvoices());
    }

    @GetMapping("/hospital/{hospitalId}")
    public ResponseEntity<?> getByHospital(@PathVariable Integer hospitalId) {
        return ResponseEntity.ok(service.getInvoicesByHospital(hospitalId));
    }

    @PostMapping("/{invoiceNumber}/pay")
    public ResponseEntity<?> pay(@PathVariable String invoiceNumber,
                                  @RequestBody Map<String, Object> body) {
        Double amount = Double.parseDouble(body.get("amount").toString());
        return ResponseEntity.ok(service.payInvoice(invoiceNumber, amount));
    }
}
