
package com.paytrack.recurring;

import java.math.BigDecimal;
import java.util.List;

public record RecurringInvoiceTemplateResponse(

        Long id,

        String customerName,

        String currency,

        Integer issueDay,

        boolean active,

        List<LineResponse> lines

) {

    public record LineResponse(

            String description,

            BigDecimal quantity,

            BigDecimal unitPrice,

            BigDecimal discountPercent

    ) {
    }
}
