
package com.paytrack.recurring;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "recurring_invoice_runs",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"template_id", "billing_period"}
        )
    }
)
public class RecurringInvoiceRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "template_id", nullable = false)
    private RecurringInvoiceTemplate template;

    private String billingPeriod;

    private Long generatedInvoiceId;

    private LocalDateTime generatedAt;

    public RecurringInvoiceRun() {
    }

    public Long getId() {
        return id;
    }

    public RecurringInvoiceTemplate getTemplate() {
        return template;
    }

    public void setTemplate(RecurringInvoiceTemplate template) {
        this.template = template;
    }

    public String getBillingPeriod() {
        return billingPeriod;
    }

    public void setBillingPeriod(String billingPeriod) {
        this.billingPeriod = billingPeriod;
    }

    public Long getGeneratedInvoiceId() {
        return generatedInvoiceId;
    }

    public void setGeneratedInvoiceId(Long generatedInvoiceId) {
        this.generatedInvoiceId = generatedInvoiceId;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
