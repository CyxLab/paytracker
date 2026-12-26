package com.paytrack.service;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

public class AllocationTest {
    private AllocationService allocationService = new AllocationService();

    @Test
    void manageAllocationsForPaymentForMultipleInvoices() throws Exception {
        List<Object[]> invoices = new ArrayList<>();
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111111", 1, "A-Customer-1", 100.00, "ISSUED"});
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111112", 2, "A-Customer-2", 200.00, "ISSUED"});
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111113", 3, "A-Customer-3", 300.00, "ISSUED"});

        // Simulate a payment of 350.00 that needs to be allocated across the three invoices
        double paymentAmount = 350.00;

        // One payment for multiple invoices : 3 invoices (100, 200, 300), 
        // payment of 350 → allocation 100+200+50, the third invoice balanceDue=250

        allocationService.allocatePaymentAcrossInvoices(invoices, paymentAmount);

        //Assertions to verify the allocation results
        assert invoices.get(0)[4].equals("PAID"); // First invoice fully paid
        assert invoices.get(1)[4].equals("PAID"); // Second invoice fully paid
        assert invoices.get(2)[3].equals(250.00); // Third invoice balance due updated to 250.00
        assert invoices.get(2)[4].equals("PARTIALLY_PAID"); // Third invoice status updated to PARTIALLY_PAID
    }

    @Test 
    void manageAllocationsForPartielPayment() throws Exception {
        // Partial Payment: Invoice of 1000, 
        // payment of 400 → allocation of 400, 
        // balanceDue=600, status PARTIALLY_PAID
        List<Object[]> invoices = new ArrayList<>();
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111114", 4, "A-Customer-4", 1000.00, "ISSUED"});

        // Simulate a payment of 350.00 that needs to be allocated across the three invoices
        double paymentAmount = 400.00;

        allocationService.allocatePaymentAcrossInvoices(invoices, paymentAmount);

        //Assertions to verify the allocation results
        assert invoices.get(0)[3].equals(600.00); // Invoice balance due updated to 600.00
        assert invoices.get(0)[4].equals("PARTIALLY_PAID"); // Invoice status updated to PARTIALLY_PAID     
    }

    // Solde de compte courant : 1 facture de 100, paiement de 150 → allocation de 100, onAccountBalance=50
    @Test
    void manageAllocationsSeeCurrentAccountBalance() throws Exception {
        List<Object[]> invoices = new ArrayList<>();
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111115", 5, "A-Customer-5", 100.00, "ISSUED"});

        double paymentAmount = 150.00;
        double onAccountBalance = allocationService.allocatePaymentAcrossInvoices(invoices, paymentAmount);

        assert invoices.get(0)[3].equals(0.00);      // balance due = 0
        assert invoices.get(0)[4].equals("PAID");    // status PAID
        assert onAccountBalance == 50.00;            // on-account balance = 50
    } 
    
    // Competition: two payments allocated to the same invoice at the same time → balanceDue cannot become negative
    @Test
    void manageAllocationsConcurrence() throws Exception {
        List<Object[]> invoices = new ArrayList<>();
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111116", 6, "A-Customer-6", 100.00, "ISSUED"});

        double paymentAmount1 = 80.00;
        double paymentAmount2 = 50.00;

        // Simulate concurrent allocation
        Thread thread1 = new Thread(() -> allocationService.allocatePaymentAcrossInvoices(invoices, paymentAmount1));
        Thread thread2 = new Thread(() -> allocationService.allocatePaymentAcrossInvoices(invoices, paymentAmount2));

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        // Assertions to verify the allocation results
        assert invoices.get(0)[3].equals(0.00);      // balance due should not be negative
        assert invoices.get(0)[4].equals("PAID");    // status should be PAID
    }     
}
