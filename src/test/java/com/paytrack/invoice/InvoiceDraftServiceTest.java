
package com.paytrack.invoice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class InvoiceDraftServiceTest {

    @Test
    void shouldCalculateInvoiceTotalForTwoLines() {

        InvoiceDraftRequest request = new InvoiceDraftRequest(
                "ABC Supplies",
                "INR",
                List.of(
                        new InvoiceDraftRequest.InvoiceLineRequest(
                                "Laptop",
                                new BigDecimal("2"),
                                new BigDecimal("50000.00"),
                                new BigDecimal("10")
                        ),
                        new InvoiceDraftRequest.InvoiceLineRequest(
                                "Mouse",
                                new BigDecimal("3"),
                                new BigDecimal("500.00"),
                                new BigDecimal("0")
                        )
                )
        );

        InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);

        InvoiceDraftService service = new InvoiceDraftService(
                new InvoiceCalculationService(),
                invoiceRepository
        );

        InvoiceDraftResponse response = service.createDraft(request);

        assertEquals(2, response.lines().size());

        assertEquals(
                0,
                new BigDecimal("90000.00").compareTo(
                        response.lines().get(0).lineTotal()
                )
        );

        assertEquals(
                0,
                new BigDecimal("1500.00").compareTo(
                        response.lines().get(1).lineTotal()
                )
        );

        assertEquals(
                0,
                new BigDecimal("91500.00").compareTo(response.total())
        );
    }
}
