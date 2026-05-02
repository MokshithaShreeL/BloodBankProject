package com.bloodbank.controller;

import com.bloodbank.service.BloodBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Endpoints consumed by the Super Admin for:
 *  - Generating text reports  GET /reports/{type}
 *  - Exporting CSV data       GET /export/{type}
 *  - Invoice download         GET /invoices/{invoiceNumber}/detail
 */
@RestController
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private BloodBankService service;

    // ── TEXT REPORTS ─────────────────────────────────────────────────────────

    @GetMapping("/api/reports/donors")
    public ResponseEntity<String> reportDonors() {
        return textResponse(service.generateDonorsReport(), "DonorsReport.txt");
    }

    @GetMapping("/api/reports/hospitals")
    public ResponseEntity<String> reportHospitals() {
        return textResponse(service.generateHospitalsReport(), "HospitalsReport.txt");
    }

    @GetMapping("/api/reports/bloodbags")
    public ResponseEntity<String> reportBloodBags() {
        return textResponse(service.generateBloodBagsReport(), "BloodBagsReport.txt");
    }

    @GetMapping("/api/reports/requests")
    public ResponseEntity<String> reportRequests() {
        return textResponse(service.generateRequestsReport(), "RequestsReport.txt");
    }

    @GetMapping("/api/reports/stock")
    public ResponseEntity<String> reportStock() {
        return textResponse(service.generateStockReport(), "StockReport.txt");
    }

    @GetMapping("/api/reports/complete")
    public ResponseEntity<String> reportComplete() {
        return textResponse(service.generateCompleteReport(), "CompleteReport.txt");
    }

    // ── CSV EXPORTS ──────────────────────────────────────────────────────────

    @GetMapping("/api/export/donors")
    public ResponseEntity<String> exportDonors() {
        return csvResponse(service.exportDonorsCsv(), "Donors_Export.csv");
    }

    @GetMapping("/api/export/hospitals")
    public ResponseEntity<String> exportHospitals() {
        return csvResponse(service.exportHospitalsCsv(), "Hospitals_Export.csv");
    }

    @GetMapping("/api/export/bloodbags")
    public ResponseEntity<String> exportBloodBags() {
        return csvResponse(service.exportBloodBagsCsv(), "BloodBags_Export.csv");
    }

    @GetMapping("/api/export/requests")
    public ResponseEntity<String> exportRequests() {
        return csvResponse(service.exportRequestsCsv(), "Requests_Export.csv");
    }

    @GetMapping("/api/export/stock")
    public ResponseEntity<String> exportStock() {
        return csvResponse(service.exportStockCsv(), "Stock_Export.csv");
    }

    // ── INVOICE DETAIL (for Download Invoice button) ─────────────────────────

    @GetMapping("/api/invoices/{invoiceNumber}/detail")
    public ResponseEntity<Map<String, Object>> invoiceDetail(
            @PathVariable String invoiceNumber) {
        Map<String, Object> detail = service.getInvoiceDetail(invoiceNumber);
        if (Boolean.FALSE.equals(detail.get("found"))) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(detail);
        }
        return ResponseEntity.ok(detail);
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────

    private ResponseEntity<String> textResponse(String content, String filename) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.TEXT_PLAIN);
        h.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        return new ResponseEntity<>(content, h, HttpStatus.OK);
    }

    private ResponseEntity<String> csvResponse(String content, String filename) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.parseMediaType("text/csv"));
        h.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        return new ResponseEntity<>(content, h, HttpStatus.OK);
    }
}