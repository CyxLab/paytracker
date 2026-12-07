package com.paytrack.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceDraftService {

    private final InvoiceCalculationService calculator;
    private final InvoiceRepository invoiceRepository;

    public InvoiceDraftService(
            InvoiceCalculationService calculator,
            InvoiceRepository invoiceRepository) {

        this.calculator = calculator;
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional
    public InvoiceDraftResponse createDraft(InvoiceDraftRequest request) {

        List<InvoiceDraftResponse.InvoiceLineResponse> responseLines =
                new ArrayList<>();

        BigDecimal invoiceTotal = BigDecimal.ZERO;

        Invoice invoice = new Invoice();
        invoice.setCustomerName(request.customerName());
        invoice.setCurrency(request.currency());
        invoice.setCreatedAt(LocalDateTime.now());

        for (InvoiceDraftRequest.InvoiceLineRequest line : request.lines()) {

            BigDecimal lineTotal = calculator.calculateLineTotal(
                    line.quantity(),
                    line.unitPrice(),
                    line.discountPercent()
            );

            invoiceTotal = invoiceTotal.add(lineTotal);

            InvoiceLine invoiceLine = new InvoiceLine();
            invoiceLine.setDescription(line.description());
            invoiceLine.setQuantity(line.quantity());
            invoiceLine.setUnitPrice(line.unitPrice());
            invoiceLine.setDiscountPercent(line.discountPercent());
            invoiceLine.setLineTotal(lineTotal);
            invoiceLine.setCurrency(request.currency());

            // Connect this line to the invoice
            invoice.addLine(invoiceLine);

            responseLines.add(
                    new InvoiceDraftResponse.InvoiceLineResponse(
                            line.description(),
                            line.quantity(),
                            line.unitPrice(),
                            line.discountPercent(),
                            lineTotal,
                            request.currency()
                    )
            );
        }

        invoiceTotal = invoiceTotal.setScale(2, RoundingMode.HALF_UP);
        invoice.setTotal(invoiceTotal);

        // Save invoice and its lines together
        invoiceRepository.save(invoice);

        return new InvoiceDraftResponse(
                request.customerName(),
                request.currency(),
                responseLines,
                invoiceTotal
        );
    }
}