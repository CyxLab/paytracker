
package com.paytrack.invoice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class InvoiceCalculationServiceTest {

    @Test
    void shouldCalculateOneInvoiceLine() {

        InvoiceCalculationService service =
                new InvoiceCalculationService();

        BigDecimal quantity = new BigDecimal("3");
        BigDecimal unitPrice = new BigDecimal("1000.00");
        BigDecimal discountPercent = new BigDecimal("10");

        BigDecimal actual = service.calculateLineTotal(
                quantity,
                unitPrice,
                discountPercent
        );

        BigDecimal expected = new BigDecimal("2700.00");

        assertEquals(0, expected.compareTo(actual));
    }
}
