
package com.paytrack.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

@Service
public class InvoiceCalculationService {

    public BigDecimal calculateLineTotal(
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal discountPercent) {

        BigDecimal subtotal = quantity.multiply(unitPrice);

        BigDecimal discountAmount = subtotal
                .multiply(discountPercent)
                .divide(
                        new BigDecimal("100"),
                        10,
                        RoundingMode.HALF_UP
                );

        BigDecimal lineTotal = subtotal.subtract(discountAmount);

        return lineTotal.setScale(2, RoundingMode.HALF_UP);
    }
}
