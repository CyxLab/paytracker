
package com.paytrack.invoice;

import java.math.BigDecimal;
import java.util.List;

public record InvoiceDraftResponse(

        String customerName,

        String currency,

        List<InvoiceLineResponse> lines,

        BigDecimal total

) {

    public record InvoiceLineResponse(

            String description,

            BigDecimal quantity,

            BigDecimal unitPrice,

            BigDecimal discountPercent,

            BigDecimal lineTotal,

            String currency

    ) {
    }
}
