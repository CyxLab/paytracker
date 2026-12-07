
package com.paytrack.recurring;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RecurringInvoiceScheduler {

    private final RecurringInvoiceGenerationService generationService;

    public RecurringInvoiceScheduler(
            RecurringInvoiceGenerationService generationService) {
        this.generationService = generationService;
    }

    // Runs every day at 12:05 AM
    @Scheduled(cron = "0 5 0 * * *")
    public void generateRecurringInvoices() {

        int generatedCount =
                generationService.processDueTemplates(LocalDate.now());

        System.out.println(
                "Recurring invoices generated today: " + generatedCount
        );
    }
}
