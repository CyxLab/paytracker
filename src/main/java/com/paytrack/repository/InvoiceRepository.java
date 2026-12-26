package com.paytrack.repository;

import com.paytrack.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findAllByTenantId(UUID tenantId);
    Optional<Invoice> findTopByOrderByInvoiceNumberDesc();
    
    @Query("SELECT i FROM Invoice i WHERE i.customer = :customer " +
           "AND i.status IN ('ISSUED', 'PARTIALLY_PAID') " +
           "ORDER BY i.dueDate ASC")
    List<Invoice> findOpenByCustomerOrderByDueDateAsc(@Param("customer") String customer);
}