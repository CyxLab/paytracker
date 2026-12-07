
package com.paytrack.invoice;

import java.math.BigDecimal;
import java.util.List;

public record InvoiceDraftRequest(

        String customerName,

        String currency,

        List<InvoiceLineRequest> lines

) {

    public record InvoiceLineRequest(

            String description,

            BigDecimal quantity,

            BigDecimal unitPrice,

            BigDecimal discountPercent

    ) {
    }
}
