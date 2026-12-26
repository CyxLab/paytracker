package com.paytrack.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

public class AllocationTest {

    private AllocationService allocationService = new AllocationService();

    @Test
    void manageAllocationsForPaymentForMultipleInvoices() throws Exception {
        List<Object[]> invoices = new ArrayList<>();
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111111", 1, "A-Customer-1", 100.00, "ISSUED"});
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111112", 2, "A-Customer-2", 200.00, "ISSUED"});
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111113", 3, "A-Customer-3", 300.00, "ISSUED"});

        // One payment for multiple invoices : 3 invoices (100, 200, 300),
        // payment of 350 → allocation 100+200+50, the third invoice balanceDue=250
        double paymentAmount = 350.00;

        double onAccountBalance = allocationService.allocatePaymentAcrossInvoices(invoices, paymentAmount);

        assertEquals("PAID", invoices.get(0)[4]);                              // First invoice fully paid
        assertEquals("PAID", invoices.get(1)[4]);                              // Second invoice fully paid
        assertEquals(250.00, (double) invoices.get(2)[3], 0.001);              // Third invoice balance due = 250.00
        assertEquals("PARTIALLY_PAID", invoices.get(2)[4]);                    // Third invoice status = PARTIALLY_PAID
        assertEquals(0.00, onAccountBalance, 0.001);                           // No remaining balance
    }

    @Test
    void manageAllocationsForPartielPayment() throws Exception {
        // Partial Payment: Invoice of 1000,
        // payment of 400 → allocation of 400,
        // balanceDue=600, status PARTIALLY_PAID
        List<Object[]> invoices = new ArrayList<>();
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111114", 4, "A-Customer-4", 1000.00, "ISSUED"});

        double paymentAmount = 400.00;

        double onAccountBalance = allocationService.allocatePaymentAcrossInvoices(invoices, paymentAmount);

        assertEquals(600.00, (double) invoices.get(0)[3], 0.001);              // Invoice balance due = 600.00
        assertEquals("PARTIALLY_PAID", invoices.get(0)[4]);                    // Invoice status = PARTIALLY_PAID
        assertEquals(0.00, onAccountBalance, 0.001);                           // No remaining balance
    }

    // Solde de compte courant : 1 facture de 100, paiement de 150 → allocation de 100, onAccountBalance=50
    @Test
    void manageAllocationsSeeCurrentAccountBalance() throws Exception {
        List<Object[]> invoices = new ArrayList<>();
        invoices.add(new Object[]{"11111111-1111-1111-1111-111111111115", 5, "A-Customer-5", 100.00, "ISSUED"});

        double paymentAmount = 150.00;
        double onAccountBalance = allocationService.allocatePaymentAcrossInvoices(invoices, paymentAmount);

        assertEquals(0.00, (double) invoices.get(0)[3], 0.001);                // balance due = 0
        assertEquals("PAID", invoices.get(0)[4]);                              // status PAID
        assertEquals(50.00, onAccountBalance, 0.001);                          // on-account balance = 50
    }

    // Competition: two payments allocated to the same invoice at the same time
    // → balanceDue cannot become negative
    @Test
    void manageAllocationsConcurrence() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int iteration = 0; iteration < 200; iteration++) {
                List<Object[]> invoices = new ArrayList<>();
                invoices.add(new Object[]{
                    "11111111-1111-1111-1111-111111111116", 6, "A-Customer-6",
                    100.00, "ISSUED"
                });

                double[] totalAllocated = {0.0};
                CountDownLatch start = new CountDownLatch(1);

                Callable<Void> task1 = () -> {
                    start.await();
                    double rest = allocationService.allocatePaymentAcrossInvoices(invoices, 80.00);
                    synchronized (totalAllocated) { totalAllocated[0] += 80.00 - rest; }
                    return null;
                };
                Callable<Void> task2 = () -> {
                    start.await();
                    double rest = allocationService.allocatePaymentAcrossInvoices(invoices, 50.00);
                    synchronized (totalAllocated) { totalAllocated[0] += 50.00 - rest; }
                    return null;
                };

                Future<?> f1 = pool.submit(task1);
                Future<?> f2 = pool.submit(task2);
                start.countDown(); // release both threads simultaneously
                f1.get();
                f2.get();

                double balance = (double) invoices.get(0)[3];
                assertEquals(0.0, balance, 0.001,
                    "Balance due must be 0 after full payment, iteration " + iteration);
                assertTrue(balance >= 0.0, "Balance due must never be negative");
                assertEquals("PAID", invoices.get(0)[4]);
                // Total allocated cannot exceed 100 (the invoice amount)
                assertTrue(totalAllocated[0] <= 100.00 + 0.001,
                    "Total allocated " + totalAllocated[0] + " exceeds invoice amount, iteration " + iteration);
            }
        } finally {
            pool.shutdownNow();
        }
    }
}