
package com.paytrack.recurring;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RecurringInvoiceTemplateRepository
        extends JpaRepository<RecurringInvoiceTemplate, Long> {

    List<RecurringInvoiceTemplate> findAllByTenantId(UUID tenantId);

    Optional<RecurringInvoiceTemplate> findByIdAndTenantId(
            Long id, UUID tenantId);
}
