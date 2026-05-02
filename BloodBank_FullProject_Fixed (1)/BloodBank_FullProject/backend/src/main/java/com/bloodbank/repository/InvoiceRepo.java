package com.bloodbank.repository;
import com.bloodbank.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface InvoiceRepo extends JpaRepository<Invoice, String> {
    List<Invoice> findByHospitalId(Integer hospitalId);
    List<Invoice> findByHospitalIdAndStatus(Integer hospitalId, String status);
}
