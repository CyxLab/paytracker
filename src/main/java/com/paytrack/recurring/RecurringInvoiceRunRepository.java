
package com.paytrack.recurring;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecurringInvoiceRunRepository
        extends JpaRepository<RecurringInvoiceRun, Long> {

    @Query("""
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
        FROM RecurringInvoiceRun r
        WHERE r.template.id = :templateId
        AND r.billingPeriod = :billingPeriod
    """)
    boolean existsByTemplateIdAndBillingPeriod(
            @Param("templateId") Long templateId,
            @Param("billingPeriod") String billingPeriod
    );
}
