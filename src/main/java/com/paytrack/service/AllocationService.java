package com.paytrack.service;

import java.util.List;

public class AllocationService {
    
    public double allocatePaymentAcrossInvoices(List<Object[]> invoices, double paymentAmount) {
        for (Object[] invoice : invoices) {
            if (paymentAmount <= 0) {
                break; // No more payment left to allocate
            }

            double invoiceAmount = (double) invoice[3];

            if (paymentAmount >= invoiceAmount) {
                // Fully allocate the invoice
                paymentAmount -= invoiceAmount;
                invoice[3] = 0.0; // Update balance due to 0
                invoice[4] = "PAID"; // Update status to PAID
            } else {
                // Partially allocate the invoice
                invoice[3] = invoiceAmount - paymentAmount; // Update balance due
                invoice[4] = "PARTIALLY_PAID"; // Update status to PARTIALLY_PAID
                paymentAmount = 0;
                break; // No more payment left to allocate
            }
        }
        return paymentAmount; // Return any remaining payment amount that couldn't be allocated
    }
}
