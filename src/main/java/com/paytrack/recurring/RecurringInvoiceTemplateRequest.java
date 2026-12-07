
package com.paytrack.recurring;

import java.math.BigDecimal;
import java.util.List;

public record RecurringInvoiceTemplateRequest(

        String customerName,

        String currency,

        Integer issueDay,

        List<LineRequest> lines

) {

    public record LineRequest(

            String description,

            BigDecimal quantity,

            BigDecimal unitPrice,

            BigDecimal discountPercent

    ) {
    }
}
