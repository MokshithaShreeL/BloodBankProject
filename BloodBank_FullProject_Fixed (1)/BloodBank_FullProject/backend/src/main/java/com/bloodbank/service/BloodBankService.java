package com.bloodbank.service;

import com.bloodbank.model.*;
import com.bloodbank.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BloodBankService {

    // ── Super Admin credentials (only login kept; coordinators/hospitals created via Admin UI) ──
    private static final String ADMIN_USERNAME = "superadmin";
    private static final String ADMIN_PASSWORD = "admin123";

    private static final Map<String, Double> BLOOD_PRICES = new LinkedHashMap<>();
    private static final List<String> VALID_GROUPS = Arrays.asList(
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DT_FMT   = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    static {
        BLOOD_PRICES.put("A+",  2500.0);
        BLOOD_PRICES.put("A-",  3000.0);
        BLOOD_PRICES.put("B+",  2500.0);
        BLOOD_PRICES.put("B-",  3000.0);
        BLOOD_PRICES.put("AB+", 3500.0);
        BLOOD_PRICES.put("AB-", 4000.0);
        BLOOD_PRICES.put("O+",  2800.0);
        BLOOD_PRICES.put("O-",  3500.0);
    }

    @Autowired private DonorRepo       donorRepo;
    @Autowired private HospitalRepo    hospitalRepo;
    @Autowired private CoordinatorRepo coordinatorRepo;
    @Autowired private BloodBagRepo    bloodBagRepo;
    @Autowired private BloodRequestRepo requestRepo;
    @Autowired private InvoiceRepo     invoiceRepo;

    // ═══════════════════════════════════════════
    //  AUTH
    // ═══════════════════════════════════════════

    public Map<String, Object> adminLogin(String username, String password) {
        Map<String, Object> res = new HashMap<>();
        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            res.put("success", true);
            res.put("role", "ADMIN");
            res.put("name", "Super Admin");
        } else {
            res.put("success", false);
            res.put("message", "Invalid admin credentials");
        }
        return res;
    }

    public Map<String, Object> coordinatorLogin(String username, String password) {
        Map<String, Object> res = new HashMap<>();
        var coord = coordinatorRepo.findByUsernameAndPassword(username, password);
        if (coord.isPresent()) {
            res.put("success", true);
            res.put("role", "COORDINATOR");
            res.put("name", coord.get().getName());
            res.put("username", coord.get().getUsername());
        } else {
            res.put("success", false);
            res.put("message", "Invalid coordinator credentials");
        }
        return res;
    }

    public Map<String, Object> hospitalLogin(Integer hospitalId, String email, String password) {
        Map<String, Object> res = new HashMap<>();
        var hospital = hospitalRepo.findByCoordinatorEmailAndCoordinatorPasswordAndHospitalId(
                email, password, hospitalId);
        if (hospital.isPresent()) {
            Hospital h = hospital.get();
            res.put("success", true);
            res.put("role", "HOSPITAL");
            res.put("hospitalId",      h.getHospitalId());
            res.put("hospitalName",    h.getName());
            res.put("coordinatorName", h.getCoordinatorName());
            res.put("balance",         h.getBalance());
        } else {
            res.put("success", false);
            res.put("message", "Invalid hospital credentials");
        }
        return res;
    }

    // ═══════════════════════════════════════════
    //  DONORS
    // ═══════════════════════════════════════════

    public Map<String, Object> registerDonor(Map<String, Object> body) {
        Map<String, Object> res = new HashMap<>();
        try {
            String contact = (String) body.get("contact");
            if (donorRepo.findByContact(contact).isPresent()) {
                res.put("success", false);
                res.put("message", "Donor already registered with this contact number!");
                return res;
            }
            String bg = ((String) body.get("bloodGroup")).toUpperCase();
            if (!VALID_GROUPS.contains(bg)) {
                res.put("success", false); res.put("message", "Invalid blood group!"); return res;
            }
            int    age    = Integer.parseInt(body.get("age").toString());
            double weight = Double.parseDouble(body.get("weight").toString());
            String health = (String) body.get("healthIssues");
            String lastDate = (String) body.get("lastDonationDate");

            boolean eligible = (age >= 18 && age <= 60 && weight >= 45
                    && !"yes".equalsIgnoreCase(health));
            if (eligible && lastDate != null && !lastDate.equalsIgnoreCase("NONE") && !lastDate.isBlank()) {
                try {
                    LocalDate last  = LocalDate.parse(lastDate, DATE_FMT);
                    long months = ChronoUnit.MONTHS.between(last, LocalDate.now());
                    if (months < 4) eligible = false;
                } catch (Exception e) { eligible = false; }
            }

            Donor donor = new Donor();
            donor.setName((String) body.get("name"));
            donor.setAge(age);
            donor.setGender((String) body.get("gender"));
            donor.setBloodGroup(bg);
            donor.setContact(contact);
            donor.setAddress((String) body.get("address"));
            donor.setWeight(weight);
            donor.setLastDonationDate(lastDate);
            donor.setIsEligible(eligible);
            donorRepo.save(donor);

            res.put("success", true);
            res.put("donorId", donor.getDonorId());
            res.put("eligible", eligible);
            res.put("message", "Donor registered successfully!");
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "Error: " + e.getMessage());
        }
        return res;
    }

    public List<Donor> getAllDonors() { return donorRepo.findAll(); }

    public Map<String, Object> donatBlood(Integer donorId) {
        Map<String, Object> res = new HashMap<>();
        var donorOpt = donorRepo.findById(donorId);
        if (donorOpt.isEmpty()) { res.put("success",false); res.put("message","Donor not found!"); return res; }
        Donor donor = donorOpt.get();
        if (!Boolean.TRUE.equals(donor.getIsEligible())) {
            res.put("success", false);
            res.put("message", "Donor not eligible. Age 18-60, weight ≥45kg, last donation >4 months ago.");
            return res;
        }
        String today = LocalDate.now().format(DATE_FMT);
        boolean donatedToday = bloodBagRepo.findByDonorId(String.valueOf(donorId))
                .stream().anyMatch(b -> today.equals(b.getCollectionDate()));
        if (donatedToday) {
            res.put("success",false);
            res.put("message","Donor already donated today! Next donation after 4 months.");
            return res;
        }
        long bagNum = bloodBagRepo.count() + 10001;
        String    bagId    = "BAG" + bagNum;
        double    volume   = 350 + new Random().nextInt(100);
        LocalDate collDate = LocalDate.now();
        LocalDate expDate  = collDate.plusDays(35);

        BloodBag bag = new BloodBag();
        bag.setBagId(bagId);
        bag.setBloodGroup(donor.getBloodGroup());
        bag.setCollectionDate(collDate.format(DATE_FMT));
        bag.setExpiryDate(expDate.format(DATE_FMT));
        bag.setDonorId(String.valueOf(donorId));
        bag.setDonorName(donor.getName());
        bag.setVolume(volume);
        bag.setStatus("Available");
        bag.setStorageLocation(getRack(donor.getBloodGroup()));
        bag.setSellingPrice(BLOOD_PRICES.getOrDefault(donor.getBloodGroup(), 2500.0));
        bloodBagRepo.save(bag);

        donor.setLastDonationDate(today);
        donor.setIsEligible(false);
        donorRepo.save(donor);

        res.put("success", true);
        res.put("bagId", bagId);
        res.put("bloodGroup", donor.getBloodGroup());
        res.put("volume", volume);
        res.put("collectionDate", bag.getCollectionDate());
        res.put("expiryDate", bag.getExpiryDate());
        res.put("storageLocation", bag.getStorageLocation());
        res.put("sellingPrice", bag.getSellingPrice());
        res.put("message", "Blood donated successfully!");
        return res;
    }

    // ═══════════════════════════════════════════
    //  HOSPITALS
    // ═══════════════════════════════════════════

    public Map<String, Object> addHospital(Map<String, Object> body) {
        Map<String, Object> res = new HashMap<>();
        String address = (String) body.get("address");
        if (hospitalRepo.existsByAddress(address)) {
            res.put("success",false); res.put("message","Hospital with same address exists!"); return res;
        }
        Hospital h = new Hospital();
        h.setName((String) body.get("name"));
        h.setContact((String) body.get("contact"));
        h.setAddress(address);
        h.setCoordinatorName((String) body.get("coordinatorName"));
        h.setCoordinatorContact((String) body.get("coordinatorContact"));
        h.setCoordinatorEmail((String) body.get("coordinatorEmail"));
        h.setCoordinatorPassword((String) body.get("coordinatorPassword"));
        h.setBalance(0.0);
        hospitalRepo.save(h);
        res.put("success", true);
        res.put("hospitalId", h.getHospitalId());
        res.put("message", "Hospital added successfully!");
        return res;
    }

    /** Returns hospital list WITHOUT coordinator login credentials */
    public List<Map<String, Object>> getAllHospitalsSafe() {
        return hospitalRepo.findAll().stream().map(h -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("hospitalId",      h.getHospitalId());
            m.put("name",            h.getName());
            m.put("contact",         h.getContact());
            m.put("address",         h.getAddress());
            m.put("coordinatorName", h.getCoordinatorName());
            m.put("balance",         h.getBalance());
            // coordinatorEmail, coordinatorPassword intentionally omitted
            return m;
        }).collect(Collectors.toList());
    }

    /** Full hospital list (for admin internal use only) */
    public List<Hospital> getAllHospitals() { return hospitalRepo.findAll(); }

    // ═══════════════════════════════════════════
    //  COORDINATORS
    // ═══════════════════════════════════════════

    public Map<String, Object> addCoordinator(Map<String, Object> body) {
        Map<String, Object> res = new HashMap<>();
        String username = (String) body.get("username");
        if (coordinatorRepo.existsByUsername(username)) {
            res.put("success",false); res.put("message","Username already exists!"); return res;
        }
        BloodBankCoordinator c = new BloodBankCoordinator();
        c.setUsername(username);
        c.setPassword((String) body.get("password"));
        c.setName((String) body.get("name"));
        c.setEmail((String) body.get("email"));
        c.setPhone((String) body.get("phone"));
        c.setJoiningDate(LocalDate.now().toString());
        coordinatorRepo.save(c);
        res.put("success", true);
        res.put("message", "Coordinator added successfully!");
        return res;
    }

    public List<BloodBankCoordinator> getAllCoordinators() { return coordinatorRepo.findAll(); }

    // ═══════════════════════════════════════════
    //  BLOOD BAGS
    // ═══════════════════════════════════════════

    public List<BloodBag> getAllBloodBags() { return bloodBagRepo.findAll(); }

    public List<BloodBag> getBloodBagsByDate(String date) { return bloodBagRepo.findByCollectionDate(date); }

    // ═══════════════════════════════════════════
    //  STOCK
    // ═══════════════════════════════════════════

    public Map<String, Object> getStock() {
        Map<String, Object> res = new LinkedHashMap<>();
        List<BloodBag> all = bloodBagRepo.findAll();
        Map<String, Integer> stock = new LinkedHashMap<>();
        for (String g : VALID_GROUPS) stock.put(g, 0);
        for (BloodBag b : all) {
            if ("Available".equals(b.getStatus()) && getDaysUntilExpiry(b) > 0)
                stock.put(b.getBloodGroup(), stock.getOrDefault(b.getBloodGroup(), 0) + 1);
        }
        List<Map<String, Object>> stockList = new ArrayList<>();
        for (Map.Entry<String, Integer> e : stock.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("bloodGroup", e.getKey());
            item.put("units",      e.getValue());
            item.put("price",      BLOOD_PRICES.getOrDefault(e.getKey(), 2500.0));
            int cnt = e.getValue();
            item.put("status", cnt == 0 ? "OUT OF STOCK" : cnt < 3 ? "CRITICAL" : cnt < 5 ? "LOW" : "GOOD");
            stockList.add(item);
        }
        res.put("stock", stockList);
        res.put("bloodPrices", BLOOD_PRICES);
        return res;
    }

    // ═══════════════════════════════════════════
    //  REQUESTS
    // ═══════════════════════════════════════════

    public Map<String, Object> createRequest(Map<String, Object> body) {
        Map<String, Object> res = new HashMap<>();
        String bg = ((String) body.get("bloodGroup")).toUpperCase();
        if (!VALID_GROUPS.contains(bg)) {
            res.put("success",false); res.put("message","Invalid blood group!"); return res;
        }
        int qty   = Integer.parseInt(body.get("quantity").toString());
        String level = (String) body.get("emergencyLevel");
        // THREE categories: HIGH (2h) | MEDIUM (4h) | LOW (8h)
        int hours = switch (level != null ? level.toUpperCase() : "") {
            case "HIGH"   -> 2;
            case "MEDIUM" -> 4;
            default       -> 8;   // LOW
        };
        Integer    hospitalId   = Integer.parseInt(body.get("hospitalId").toString());
        String     hospitalName = (String) body.get("hospitalName");
        LocalDateTime now = LocalDateTime.now();

        BloodRequest req = new BloodRequest();
        req.setHospitalId(hospitalId);
        req.setHospitalName(hospitalName);
        req.setBloodGroup(bg);
        req.setQuantity(qty);
        req.setStatus("Pending");
        req.setDateTime(now.format(DT_FMT));
        req.setApprovedUnits(0);
        req.setEmergencyLevel(level != null ? level.toUpperCase() : "LOW");
        req.setRequiredWithinHours(hours);
        req.setRequestTime(now.format(DT_FMT));
        req.setRequiredByTime(now.plusHours(hours).format(DT_FMT));
        req.setIssuedBags("");
        req.setTotalCost(0.0);
        requestRepo.save(req);

        res.put("success", true);
        res.put("requestId", req.getRequestId());
        res.put("estimatedCost", qty * BLOOD_PRICES.getOrDefault(bg, 2500.0));
        res.put("message", "Blood request submitted successfully!");
        return res;
    }

    public List<BloodRequest> getAllRequests() { return requestRepo.findAll(); }

    public List<BloodRequest> getRequestsByHospital(Integer hospitalId) {
        return requestRepo.findByHospitalId(hospitalId);
    }

    public Map<String, Object> processRequest(Integer requestId, String action, Integer units) {
        Map<String, Object> res = new HashMap<>();
        var reqOpt = requestRepo.findById(requestId);
        if (reqOpt.isEmpty()) { res.put("success",false); res.put("message","Request not found!"); return res; }
        BloodRequest req = reqOpt.get();

        if ("REJECT".equals(action)) {
            req.setStatus("Rejected");
            requestRepo.save(req);
            res.put("success",true); res.put("message","Request rejected."); return res;
        }

        List<BloodBag> available = bloodBagRepo.findByBloodGroupAndStatus(req.getBloodGroup(), "Available")
                .stream().filter(b -> getDaysUntilExpiry(b) > 0)
                .sorted(Comparator.comparingLong(this::getDaysUntilExpiry))
                .toList();

        if (available.isEmpty()) {
            res.put("success",false);
            res.put("message","No stock available for " + req.getBloodGroup());
            return res;
        }

        int toApprove;
        if ("APPROVE_FULL".equals(action)) {
            if (available.size() < req.getQuantity()) {
                res.put("success",false);
                res.put("message","Not enough stock. Available: " + available.size() + ", Required: " + req.getQuantity());
                return res;
            }
            toApprove = req.getQuantity();
        } else {
            toApprove = Math.min(units != null ? units : 1, Math.min(available.size(), req.getQuantity()));
        }

        double cost = 0;
        List<String> issuedBagIds = new ArrayList<>();
        String existing = req.getIssuedBags();
        if (existing != null && !existing.isBlank())
            issuedBagIds.addAll(Arrays.asList(existing.split(",")));

        for (int i = 0; i < toApprove; i++) {
            BloodBag bag = available.get(i);
            bag.setStatus("Issued");
            bag.setIssuedTo(req.getHospitalName());
            bag.setIssuedDate(LocalDate.now().format(DATE_FMT));
            bloodBagRepo.save(bag);
            issuedBagIds.add(bag.getBagId());
            cost += bag.getSellingPrice();
        }

        req.setApprovedUnits(req.getApprovedUnits() + toApprove);
        req.setTotalCost(req.getTotalCost() + cost);
        req.setQuantity(req.getQuantity() - toApprove);
        req.setIssuedBags(String.join(",", issuedBagIds));
        req.setStatus(req.getQuantity() == 0 ? "Approved" : "Partially Approved");
        requestRepo.save(req);

        if ("Approved".equals(req.getStatus()))
            generateInvoice(req, issuedBagIds, cost);

        res.put("success",      true);
        res.put("approvedUnits",toApprove);
        res.put("totalCost",    req.getTotalCost());
        res.put("issuedBags",   issuedBagIds);
        res.put("status",       req.getStatus());
        res.put("message",      "Request processed successfully!");
        return res;
    }

    private void generateInvoice(BloodRequest req, List<String> issuedBagIds, double cost) {
        String invoiceNumber = "INV" + System.currentTimeMillis();
        req.setInvoiceNumber(invoiceNumber);
        requestRepo.save(req);

        StringBuilder items = new StringBuilder("[");
        for (String bagId : req.getIssuedBags().split(",")) {
            bloodBagRepo.findById(bagId).ifPresent(bag ->
                items.append("{\"desc\":\"Blood Bag - ").append(bag.getBloodGroup())
                     .append("\",\"qty\":1,\"price\":").append(bag.getSellingPrice()).append("},")
            );
        }
        if (items.charAt(items.length()-1) == ',') items.deleteCharAt(items.length()-1);
        items.append("]");

        double subtotal = req.getTotalCost();
        double tax      = subtotal * 0.05;
        double total    = subtotal + tax;

        Invoice inv = new Invoice();
        inv.setInvoiceNumber(invoiceNumber);
        inv.setHospitalId(req.getHospitalId());
        inv.setHospitalName(req.getHospitalName());
        inv.setInvoiceDate(LocalDate.now().format(DATE_FMT));
        inv.setItems(items.toString());
        inv.setSubtotal(subtotal);
        inv.setTax(tax);
        inv.setTotalAmount(total);
        inv.setStatus("PENDING");
        invoiceRepo.save(inv);

        hospitalRepo.findById(req.getHospitalId()).ifPresent(h -> {
            h.setBalance(h.getBalance() + total);
            hospitalRepo.save(h);
        });
    }

    // ═══════════════════════════════════════════
    //  INVOICES
    // ═══════════════════════════════════════════

    public List<Invoice> getInvoicesByHospital(Integer hospitalId) {
        return invoiceRepo.findByHospitalId(hospitalId);
    }

    public Map<String, Object> payInvoice(String invoiceNumber, Double amount) {
        Map<String, Object> res = new HashMap<>();
        var invOpt = invoiceRepo.findById(invoiceNumber);
        if (invOpt.isEmpty()) { res.put("success",false); res.put("message","Invoice not found!"); return res; }
        Invoice inv = invOpt.get();
        if (amount < inv.getTotalAmount()) {
            res.put("success",false); res.put("message","Insufficient payment amount!"); return res;
        }
        inv.setStatus("PAID");
        invoiceRepo.save(inv);
        hospitalRepo.findById(inv.getHospitalId()).ifPresent(h -> {
            h.setBalance(h.getBalance() - inv.getTotalAmount());
            hospitalRepo.save(h);
        });
        res.put("success",true); res.put("message","Payment successful!");
        return res;
    }

    public List<Invoice> getAllInvoices() { return invoiceRepo.findAll(); }

    /**
     * Returns invoice detail for download — used by the Download Invoice button
     * in the pending-requests table.
     */
    public Map<String, Object> getInvoiceDetail(String invoiceNumber) {
        Map<String, Object> res = new HashMap<>();
        var invOpt = invoiceRepo.findById(invoiceNumber);
        if (invOpt.isEmpty()) { res.put("found", false); return res; }
        Invoice inv = invOpt.get();
        res.put("found",         true);
        res.put("invoiceNumber", inv.getInvoiceNumber());
        res.put("hospitalName",  inv.getHospitalName());
        res.put("invoiceDate",   inv.getInvoiceDate());
        res.put("items",         inv.getItems());
        res.put("subtotal",      inv.getSubtotal());
        res.put("tax",           inv.getTax());
        res.put("totalAmount",   inv.getTotalAmount());
        res.put("status",        inv.getStatus());
        return res;
    }

    // ═══════════════════════════════════════════
    //  DASHBOARD / URGENCY
    // ═══════════════════════════════════════════

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDonors",      donorRepo.count());
        stats.put("eligibleDonors",   donorRepo.findByIsEligible(true).size());
        stats.put("totalHospitals",   hospitalRepo.count());
        stats.put("totalCoordinators",coordinatorRepo.count());
        stats.put("totalBags",        bloodBagRepo.count());
        stats.put("availableBags",    bloodBagRepo.findByStatus("Available").stream()
                .filter(b -> getDaysUntilExpiry(b) > 0).count());
        stats.put("issuedBags",       bloodBagRepo.findByStatus("Issued").size());
        stats.put("pendingRequests",  requestRepo.findByStatus("Pending").size());
        stats.put("approvedRequests", requestRepo.findByStatus("Approved").size());
        double revenue = requestRepo.findAll().stream()
                .mapToDouble(r -> r.getTotalCost() != null ? r.getTotalCost() : 0).sum();
        stats.put("totalRevenue", revenue);

        List<BloodBag> bags = bloodBagRepo.findAll();
        long critical = bags.stream().filter(b -> { long d = getDaysUntilExpiry(b); return d >= 0 && d <= 3; }).count();
        long warning  = bags.stream().filter(b -> { long d = getDaysUntilExpiry(b); return d >= 4 && d <= 7; }).count();
        stats.put("criticalExpiry", critical);
        stats.put("warningExpiry",  warning);
        return stats;
    }

    public Map<String, Object> getUrgencyDashboard() {
        Map<String, Object> res = new HashMap<>();
        List<BloodRequest> pending = requestRepo.findByStatusIn(
                Arrays.asList("Pending", "Partially Approved"));
        List<Map<String, Object>> items = new ArrayList<>();
        int critical = 0, veryUrgent = 0, urgent = 0, normal = 0;
        for (BloodRequest r : pending) {
            Map<String, Object> item = new HashMap<>();
            item.put("requestId",          r.getRequestId());
            item.put("hospitalName",       r.getHospitalName());
            item.put("bloodGroup",         r.getBloodGroup());
            item.put("quantity",           r.getQuantity());
            item.put("emergencyLevel",     r.getEmergencyLevel());
            item.put("requiredWithinHours",r.getRequiredWithinHours());
            item.put("status",             r.getStatus());
            item.put("invoiceNumber",      r.getInvoiceNumber());   // ← for invoice download
            String timeLeft = getTimeLeft(r);
            item.put("timeLeft", timeLeft);
            String urgency;
            if      (timeLeft.contains("Overdue"))             { urgency = "CRITICAL";   critical++; }
            else if (r.getRequiredWithinHours() <= 1)          { urgency = "VERY_URGENT";veryUrgent++; }
            else if (r.getRequiredWithinHours() <= 3)          { urgency = "URGENT";     urgent++; }
            else                                                { urgency = "NORMAL";     normal++; }
            item.put("urgency", urgency);
            items.add(item);
        }
        res.put("requests",   items);
        res.put("critical",   critical);
        res.put("veryUrgent", veryUrgent);
        res.put("urgent",     urgent);
        res.put("normal",     normal);
        res.put("total",      pending.size());
        return res;
    }

    // ═══════════════════════════════════════════
    //  REPORTS  (Super Admin)
    // ═══════════════════════════════════════════

    /** Donors Report text */
    public String generateDonorsReport() {
        List<Donor> donors = donorRepo.findAll();
        StringBuilder sb = new StringBuilder();
        String ts = LocalDateTime.now().format(DT_FMT);
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║           BLOOD BANK MANAGEMENT SYSTEM                  ║\n");
        sb.append("║                   DONORS REPORT                         ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n");
        sb.append("Generated: ").append(ts).append("\n\n");

        sb.append(String.format("%-6s %-20s %-5s %-8s %-6s %-12s %-10s%n",
                "ID","Name","Age","Group","Weight","Contact","Eligible"));
        sb.append("-".repeat(75)).append("\n");
        for (Donor d : donors) {
            sb.append(String.format("%-6d %-20s %-5d %-8s %-6.0f %-12s %-10s%n",
                    d.getDonorId(), truncate(d.getName(),20),
                    d.getAge(), d.getBloodGroup(), d.getWeight(),
                    d.getContact(), Boolean.TRUE.equals(d.getIsEligible()) ? "YES" : "NO"));
        }
        sb.append("\n");
        sb.append("── SUMMARY ──────────────────────────────────────────────\n");
        sb.append("Total Donors   : ").append(donors.size()).append("\n");
        sb.append("Eligible       : ").append(donors.stream().filter(d -> Boolean.TRUE.equals(d.getIsEligible())).count()).append("\n");
        sb.append("Not Eligible   : ").append(donors.stream().filter(d -> !Boolean.TRUE.equals(d.getIsEligible())).count()).append("\n");
        appendBloodGroupBreakdown(sb, donors.stream().map(Donor::getBloodGroup).collect(Collectors.toList()));
        return sb.toString();
    }

    /** Hospitals Report text */
    public String generateHospitalsReport() {
        List<Hospital> hospitals = hospitalRepo.findAll();
        StringBuilder sb = new StringBuilder();
        String ts = LocalDateTime.now().format(DT_FMT);
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║           BLOOD BANK MANAGEMENT SYSTEM                  ║\n");
        sb.append("║                 HOSPITALS REPORT                        ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n");
        sb.append("Generated: ").append(ts).append("\n\n");

        sb.append(String.format("%-5s %-25s %-15s %-12s%n","ID","Name","Coordinator","Balance"));
        sb.append("-".repeat(62)).append("\n");
        for (Hospital h : hospitals) {
            sb.append(String.format("%-5d %-25s %-15s ₹%-11.2f%n",
                    h.getHospitalId(), truncate(h.getName(),25),
                    truncate(h.getCoordinatorName(),15), h.getBalance()));
        }
        sb.append("\nTotal Hospitals: ").append(hospitals.size()).append("\n");
        double totalBalance = hospitals.stream().mapToDouble(h -> h.getBalance() != null ? h.getBalance() : 0).sum();
        sb.append("Total Outstanding Balance: ₹").append(String.format("%.2f", totalBalance)).append("\n");
        return sb.toString();
    }

    /** Blood Bags Report text */
    public String generateBloodBagsReport() {
        List<BloodBag> bags = bloodBagRepo.findAll();
        StringBuilder sb = new StringBuilder();
        String ts = LocalDateTime.now().format(DT_FMT);
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║           BLOOD BANK MANAGEMENT SYSTEM                  ║\n");
        sb.append("║               BLOOD BAGS REPORT                         ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n");
        sb.append("Generated: ").append(ts).append("\n\n");

        sb.append(String.format("%-12s %-6s %-12s %-12s %-12s %-8s%n",
                "Bag ID","Group","Collected","Expiry","Status","Price"));
        sb.append("-".repeat(66)).append("\n");
        for (BloodBag b : bags) {
            sb.append(String.format("%-12s %-6s %-12s %-12s %-12s ₹%-7.0f%n",
                    b.getBagId(), b.getBloodGroup(), b.getCollectionDate(),
                    b.getExpiryDate(), b.getStatus(), b.getSellingPrice()));
        }
        sb.append("\n── SUMMARY ──────────────────────────────────────────────\n");
        sb.append("Total Bags     : ").append(bags.size()).append("\n");
        sb.append("Available      : ").append(bags.stream().filter(b -> "Available".equals(b.getStatus()) && getDaysUntilExpiry(b) > 0).count()).append("\n");
        sb.append("Issued         : ").append(bags.stream().filter(b -> "Issued".equals(b.getStatus())).count()).append("\n");
        sb.append("Expired        : ").append(bags.stream().filter(b -> getDaysUntilExpiry(b) <= 0 && "Available".equals(b.getStatus())).count()).append("\n");
        return sb.toString();
    }

    /** Requests Report text */
    public String generateRequestsReport() {
        List<BloodRequest> requests = requestRepo.findAll();
        StringBuilder sb = new StringBuilder();
        String ts = LocalDateTime.now().format(DT_FMT);
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║           BLOOD BANK MANAGEMENT SYSTEM                  ║\n");
        sb.append("║              BLOOD REQUESTS REPORT                      ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n");
        sb.append("Generated: ").append(ts).append("\n\n");

        sb.append(String.format("%-6s %-20s %-6s %-5s %-14s %-12s%n",
                "ID","Hospital","Group","Qty","Status","Emergency"));
        sb.append("-".repeat(70)).append("\n");
        for (BloodRequest r : requests) {
            sb.append(String.format("%-6d %-20s %-6s %-5d %-14s %-12s%n",
                    r.getRequestId(), truncate(r.getHospitalName(),20),
                    r.getBloodGroup(), r.getQuantity(),
                    r.getStatus(), r.getEmergencyLevel()));
        }
        sb.append("\n── SUMMARY ──────────────────────────────────────────────\n");
        sb.append("Total Requests   : ").append(requests.size()).append("\n");
        sb.append("Pending          : ").append(requests.stream().filter(r -> "Pending".equals(r.getStatus())).count()).append("\n");
        sb.append("Approved         : ").append(requests.stream().filter(r -> "Approved".equals(r.getStatus())).count()).append("\n");
        sb.append("Rejected         : ").append(requests.stream().filter(r -> "Rejected".equals(r.getStatus())).count()).append("\n");
        sb.append("HIGH Emergency   : ").append(requests.stream().filter(r -> "HIGH".equals(r.getEmergencyLevel())).count()).append("\n");
        sb.append("MEDIUM Emergency : ").append(requests.stream().filter(r -> "MEDIUM".equals(r.getEmergencyLevel())).count()).append("\n");
        sb.append("LOW Emergency    : ").append(requests.stream().filter(r -> "LOW".equals(r.getEmergencyLevel())).count()).append("\n");
        return sb.toString();
    }

    /** Stock Report text */
    public String generateStockReport() {
        Map<String, Object> stockData = getStock();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> stockList = (List<Map<String, Object>>) stockData.get("stock");
        StringBuilder sb = new StringBuilder();
        String ts = LocalDateTime.now().format(DT_FMT);
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║           BLOOD BANK MANAGEMENT SYSTEM                  ║\n");
        sb.append("║                  STOCK REPORT                           ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n");
        sb.append("Generated: ").append(ts).append("\n\n");

        sb.append(String.format("%-10s %-8s %-12s %-15s%n","Blood Group","Units","Price/Unit","Status"));
        sb.append("-".repeat(48)).append("\n");
        for (Map<String, Object> s : stockList) {
            sb.append(String.format("%-10s %-8d ₹%-11.0f %-15s%n",
                    s.get("bloodGroup"), s.get("units"), s.get("price"), s.get("status")));
        }
        int totalUnits = stockList.stream().mapToInt(s -> (int) s.get("units")).sum();
        sb.append("\nTotal Available Units: ").append(totalUnits).append("\n");

        // Low stock alerts
        List<Map<String, Object>> low = stockList.stream()
                .filter(s -> "CRITICAL".equals(s.get("status")) || "OUT OF STOCK".equals(s.get("status")))
                .collect(Collectors.toList());
        if (!low.isEmpty()) {
            sb.append("\n⚠ LOW STOCK ALERTS:\n");
            for (Map<String, Object> s : low)
                sb.append("  • ").append(s.get("bloodGroup")).append(" — ").append(s.get("status")).append("\n");
        }
        return sb.toString();
    }

    /** Complete System Report text */
    public String generateCompleteReport() {
        Map<String, Object> stats = getDashboardStats();
        StringBuilder sb = new StringBuilder();
        String ts = LocalDateTime.now().format(DT_FMT);
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║           BLOOD BANK MANAGEMENT SYSTEM                  ║\n");
        sb.append("║             COMPLETE SYSTEM REPORT                      ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n");
        sb.append("Generated: ").append(ts).append("\n\n");

        sb.append("── SYSTEM SUMMARY ───────────────────────────────────────\n");
        sb.append("Total Donors       : ").append(stats.get("totalDonors")).append("\n");
        sb.append("Total Hospitals    : ").append(stats.get("totalHospitals")).append("\n");
        sb.append("Total Blood Bags   : ").append(stats.get("totalBags")).append("\n");
        sb.append("Total Requests     : ").append(requestRepo.count()).append("\n");
        sb.append("Total Coordinators : ").append(stats.get("totalCoordinators")).append("\n\n");

        sb.append("── FINANCIAL SUMMARY ────────────────────────────────────\n");
        double totalRevenue = (double) stats.get("totalRevenue");
        double pendingBal   = hospitalRepo.findAll().stream()
                .mapToDouble(h -> h.getBalance() != null ? h.getBalance() : 0).sum();
        sb.append("Total Revenue      : ₹").append(String.format("%.2f", totalRevenue)).append("\n");
        sb.append("Pending Balance    : ₹").append(String.format("%.2f", pendingBal)).append("\n\n");

        sb.append("── CURRENT STATUS ───────────────────────────────────────\n");
        sb.append("Available Bags     : ").append(stats.get("availableBags")).append("\n");
        sb.append("Issued Bags        : ").append(stats.get("issuedBags")).append("\n");
        sb.append("Pending Requests   : ").append(stats.get("pendingRequests")).append("\n");
        sb.append("Approved Requests  : ").append(stats.get("approvedRequests")).append("\n\n");

        sb.append("── CURRENT ALERTS ───────────────────────────────────────\n");
        sb.append("Expiry Alert (≤3d) : ").append(stats.get("criticalExpiry")).append(" bags\n");
        sb.append("Warning  (4-7d)    : ").append(stats.get("warningExpiry")).append(" bags\n\n");

        sb.append(generateStockReport()).append("\n");
        sb.append(generateDonorsReport()).append("\n");
        sb.append(generateHospitalsReport()).append("\n");
        sb.append(generateRequestsReport());
        return sb.toString();
    }

    // ═══════════════════════════════════════════
    //  CSV EXPORTS  (Super Admin)
    // ═══════════════════════════════════════════

    public String exportDonorsCsv() {
        StringBuilder sb = new StringBuilder("DonorId,Name,Age,Gender,BloodGroup,Contact,Address,Weight,LastDonationDate,Eligible\n");
        for (Donor d : donorRepo.findAll()) {
            sb.append(csv(d.getDonorId(),d.getName(),d.getAge(),d.getGender(),d.getBloodGroup(),
                    d.getContact(),d.getAddress(),d.getWeight(),d.getLastDonationDate(),
                    Boolean.TRUE.equals(d.getIsEligible())?"YES":"NO")).append("\n");
        }
        return sb.toString();
    }

    public String exportHospitalsCsv() {
        StringBuilder sb = new StringBuilder("HospitalId,Name,Contact,Address,CoordinatorName,Balance\n");
        for (Hospital h : hospitalRepo.findAll()) {
            sb.append(csv(h.getHospitalId(),h.getName(),h.getContact(),h.getAddress(),
                    h.getCoordinatorName(),h.getBalance())).append("\n");
        }
        return sb.toString();
    }

    public String exportBloodBagsCsv() {
        StringBuilder sb = new StringBuilder("BagId,BloodGroup,CollectionDate,ExpiryDate,DonorId,DonorName,Volume,Status,StorageLocation,SellingPrice\n");
        for (BloodBag b : bloodBagRepo.findAll()) {
            sb.append(csv(b.getBagId(),b.getBloodGroup(),b.getCollectionDate(),b.getExpiryDate(),
                    b.getDonorId(),b.getDonorName(),b.getVolume(),b.getStatus(),
                    b.getStorageLocation(),b.getSellingPrice())).append("\n");
        }
        return sb.toString();
    }

    public String exportRequestsCsv() {
        StringBuilder sb = new StringBuilder("RequestId,HospitalId,HospitalName,BloodGroup,Quantity,Status,EmergencyLevel,RequestTime,RequiredByTime,TotalCost,InvoiceNumber\n");
        for (BloodRequest r : requestRepo.findAll()) {
            sb.append(csv(r.getRequestId(),r.getHospitalId(),r.getHospitalName(),r.getBloodGroup(),
                    r.getQuantity(),r.getStatus(),r.getEmergencyLevel(),r.getRequestTime(),
                    r.getRequiredByTime(),r.getTotalCost(),r.getInvoiceNumber())).append("\n");
        }
        return sb.toString();
    }

    public String exportStockCsv() {
        StringBuilder sb = new StringBuilder("BloodGroup,AvailableUnits,PricePerUnit,Status\n");
        Map<String, Object> stockData = getStock();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> stockList = (List<Map<String, Object>>) stockData.get("stock");
        for (Map<String, Object> s : stockList) {
            sb.append(csv(s.get("bloodGroup"),s.get("units"),s.get("price"),s.get("status"))).append("\n");
        }
        return sb.toString();
    }

    /** All data combined CSV (with section headers) */
    public Map<String, String> exportAllCsv() {
        Map<String, String> files = new LinkedHashMap<>();
        files.put("Donors_Export.csv",     exportDonorsCsv());
        files.put("Hospitals_Export.csv",  exportHospitalsCsv());
        files.put("BloodBags_Export.csv",  exportBloodBagsCsv());
        files.put("Requests_Export.csv",   exportRequestsCsv());
        files.put("Stock_Export.csv",      exportStockCsv());
        return files;
    }

    // ═══════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════

    public Map<String, Object> getDashboard() { return getDashboardStats(); }

    private String getTimeLeft(BloodRequest r) {
        try {
            LocalDateTime required = LocalDateTime.parse(r.getRequiredByTime(), DT_FMT);
            LocalDateTime now      = LocalDateTime.now();
            if (now.isAfter(required)) {
                long h = ChronoUnit.HOURS.between(required, now);
                return "Overdue by " + h + "h";
            }
            long h = ChronoUnit.HOURS.between(now, required);
            long m = ChronoUnit.MINUTES.between(now, required) % 60;
            if (h > 24) return (h / 24) + "d left";
            if (h > 0)  return h + "h " + m + "m left";
            return m + "m left";
        } catch (Exception e) { return "Unknown"; }
    }

    private long getDaysUntilExpiry(BloodBag bag) {
        try {
            LocalDate expiry = LocalDate.parse(bag.getExpiryDate(), DATE_FMT);
            return ChronoUnit.DAYS.between(LocalDate.now(), expiry);
        } catch (Exception e) { return -1; }
    }

    private String getRack(String bg) {
        return switch (bg) {
            case "A+"  -> "Rack-A1";
            case "A-"  -> "Rack-A2";
            case "B+"  -> "Rack-B1";
            case "B-"  -> "Rack-B2";
            case "AB+" -> "Rack-AB1";
            case "AB-" -> "Rack-AB2";
            case "O+"  -> "Rack-O1";
            case "O-"  -> "Rack-O2";
            default    -> "Rack-General";
        };
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private void appendBloodGroupBreakdown(StringBuilder sb, List<String> groups) {
        sb.append("\nBlood Group Breakdown:\n");
        Map<String, Long> counts = groups.stream()
                .collect(Collectors.groupingBy(g -> g, Collectors.counting()));
        VALID_GROUPS.forEach(g -> sb.append("  ").append(g).append(": ")
                .append(counts.getOrDefault(g, 0L)).append("\n"));
    }

    /** Safe CSV value: escape commas and quotes */
    private String csvVal(Object v) {
        if (v == null) return "";
        String s = v.toString();
        if (s.contains(",") || s.contains("\"") || s.contains("\n"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private String csv(Object... vals) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vals.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(csvVal(vals[i]));
        }
        return sb.toString();
    }

    public Map<String, Double> getBloodPrices() { return BLOOD_PRICES; }
    public List<String> getValidGroups()         { return VALID_GROUPS; }

    public List<BloodBag> getDonationsByDateRange(String startDate, String endDate) {
        return bloodBagRepo.findAll().stream()
                .filter(b -> {
                    try {
                        LocalDate d = LocalDate.parse(b.getCollectionDate(), DATE_FMT);
                        LocalDate s = LocalDate.parse(startDate, DATE_FMT);
                        LocalDate e = LocalDate.parse(endDate,   DATE_FMT);
                        return !d.isBefore(s) && !d.isAfter(e);
                    } catch (Exception ex) { return false; }
                }).toList();
    }
}