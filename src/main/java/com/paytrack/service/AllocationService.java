package com.paytrack.service;

import java.util.List;

public class AllocationService {
    
        public double allocatePaymentAcrossInvoices(List<Object[]> invoices, double paymentAmount) {
            synchronized (invoices) {
                for (Object[] invoice : invoices) {
                    if (paymentAmount <= 0) break;

                    double invoiceAmount = (double) invoice[3];

                    if (paymentAmount >= invoiceAmount) {
                        paymentAmount -= invoiceAmount;
                        invoice[3] = 0.0;
                        invoice[4] = "PAID";
                    } else {
                        invoice[3] = invoiceAmount - paymentAmount;
                        invoice[4] = "PARTIALLY_PAID";
                        paymentAmount = 0;
                        break;
                    }
                }
            }
            return paymentAmount;
        } 
}
