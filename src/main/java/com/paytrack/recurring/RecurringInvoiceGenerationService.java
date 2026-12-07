
package com.paytrack.recurring;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paytrack.invoice.InvoiceCalculationService;
import com.paytrack.model.Invoice;
import com.paytrack.model.InvoiceLineItem;
import com.paytrack.repository.InvoiceRepository;
import com.paytrack.service.InvoiceNumberGenerator;

@Service
public class RecurringInvoiceGenerationService {

    private final RecurringInvoiceTemplateRepository templateRepository;
    private final RecurringInvoiceRunRepository runRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceCalculationService calculationService;
    private final InvoiceNumberGenerator invoiceNumberGenerator;

    public RecurringInvoiceGenerationService(
            RecurringInvoiceTemplateRepository templateRepository,
            RecurringInvoiceRunRepository runRepository,
            InvoiceRepository invoiceRepository,
            InvoiceCalculationService calculationService,
            InvoiceNumberGenerator invoiceNumberGenerator) {

        this.templateRepository = templateRepository;
        this.runRepository = runRepository;
        this.invoiceRepository = invoiceRepository;
        this.calculationService = calculationService;
        this.invoiceNumberGenerator = invoiceNumberGenerator;
    }

    @Transactional
    public int processDueTemplates(LocalDate today) {

        List<RecurringInvoiceTemplate> templates =
                templateRepository.findAll();

        int generatedCount = 0;
        String billingPeriod = YearMonth.from(today).toString();

        for (RecurringInvoiceTemplate template : templates) {

            if (!template.isActive()) {
                continue;
            }

            int issueDay = Math.min(
                    template.getIssueDay(),
                    today.lengthOfMonth()
            );

            if (today.getDayOfMonth() != issueDay) {
                continue;
            }

            if (runRepository.existsByTemplateIdAndBillingPeriod(
                    template.getId(), billingPeriod)) {
                continue;
            }

            Invoice invoice = new Invoice();

            invoice.setTenantId(template.getTenantId());
            invoice.setCustomer(template.getCustomerName());
            invoice.setCurrency(template.getCurrency());
            invoice.setStatus("ISSUED");

            invoice.setInvoiceNumber(
                    invoiceNumberGenerator.nextNumber(
                            template.getTenantId(),
                            String.valueOf(today.getYear())
                    )
            );

            BigDecimal total = BigDecimal.ZERO;

            for (RecurringInvoiceTemplateLine templateLine
                    : template.getLines()) {

                BigDecimal lineTotal =
                        calculationService.calculateLineTotal(
                                templateLine.getQuantity(),
                                templateLine.getUnitPrice(),
                                templateLine.getDiscountPercent()
                        );

                total = total.add(lineTotal);

                InvoiceLineItem invoiceLine = new InvoiceLineItem();

                invoiceLine.setDescription(
                        templateLine.getDescription()
                );
                invoiceLine.setQuantity(
                        templateLine.getQuantity()
                );
                invoiceLine.setUnitPrice(
                        templateLine.getUnitPrice()
                );
                invoiceLine.setDiscountPercent(
                        templateLine.getDiscountPercent()
                );
                invoiceLine.setLineTotal(lineTotal);
                invoiceLine.setCurrency(template.getCurrency());

                invoice.addLine(invoiceLine);
            }

            invoice.setAmount(
                    total.setScale(2, RoundingMode.HALF_UP)
            );

            Invoice savedInvoice = invoiceRepository.save(invoice);

            RecurringInvoiceRun run = new RecurringInvoiceRun();
            run.setTemplate(template);
            run.setBillingPeriod(billingPeriod);
            run.setGeneratedInvoiceId(savedInvoice.getId());
            run.setGeneratedAt(LocalDateTime.now());

            runRepository.save(run);

            generatedCount++;
        }

        return generatedCount;
    }
}
