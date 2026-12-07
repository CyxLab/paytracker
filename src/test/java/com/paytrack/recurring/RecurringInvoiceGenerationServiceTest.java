
package com.paytrack.recurring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.paytrack.invoice.InvoiceCalculationService;
import com.paytrack.model.Invoice;
import com.paytrack.model.InvoiceLineItem;
import com.paytrack.repository.InvoiceRepository;
import com.paytrack.service.InvoiceNumberGenerator;

class RecurringInvoiceGenerationServiceTest {

    private final UUID tenantId =
            UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void shouldGenerateInvoiceOnScheduledDay() {

        RecurringInvoiceTemplate template =
                new RecurringInvoiceTemplate();

        template.setTenantId(tenantId);
        template.setCustomerName("ABC Supplies");
        template.setCurrency("INR");
        template.setIssueDay(4);

        RecurringInvoiceTemplateLine line =
                new RecurringInvoiceTemplateLine();

        line.setDescription("Laptop");
        line.setQuantity(new BigDecimal("2"));
        line.setUnitPrice(new BigDecimal("50000"));
        line.setDiscountPercent(new BigDecimal("10"));

        template.addLine(line);

        RecurringInvoiceTemplateRepository templateRepository =
                mock(RecurringInvoiceTemplateRepository.class);

        RecurringInvoiceRunRepository runRepository =
                mock(RecurringInvoiceRunRepository.class);

        InvoiceRepository invoiceRepository =
                mock(InvoiceRepository.class);

        InvoiceNumberGenerator invoiceNumberGenerator =
                mock(InvoiceNumberGenerator.class);

        when(templateRepository.findAll())
                .thenReturn(List.of(template));

        when(runRepository.existsByTemplateIdAndBillingPeriod(
                any(), eq("2026-12")))
                .thenReturn(false);

        when(invoiceNumberGenerator.nextNumber(tenantId, "2026"))
                .thenReturn(123);

        when(invoiceRepository.save(any(Invoice.class)))
                .thenAnswer(invocation -> {
                    Invoice invoice = invocation.getArgument(0);
                    invoice.setId(101L);
                    return invoice;
                });

        RecurringInvoiceGenerationService service =
                new RecurringInvoiceGenerationService(
                        templateRepository,
                        runRepository,
                        invoiceRepository,
                        new InvoiceCalculationService(),
                        invoiceNumberGenerator
                );

        int generated = service.processDueTemplates(
                LocalDate.of(2026, 12, 4)
        );

        assertEquals(1, generated);

        ArgumentCaptor<Invoice> invoiceCaptor =
                ArgumentCaptor.forClass(Invoice.class);

        verify(invoiceRepository, times(1))
                .save(invoiceCaptor.capture());

        Invoice generatedInvoice = invoiceCaptor.getValue();

        assertEquals("ABC Supplies", generatedInvoice.getCustomer());
        assertEquals(tenantId, generatedInvoice.getTenantId());
        assertEquals("ISSUED", generatedInvoice.getStatus());
        assertEquals(123, generatedInvoice.getInvoiceNumber());
        assertEquals("INR", generatedInvoice.getCurrency());

        // Verify invoice line details
        assertEquals(1, generatedInvoice.getLines().size());

        InvoiceLineItem generatedLine =
                generatedInvoice.getLines().get(0);

        assertEquals("Laptop", generatedLine.getDescription());
        assertEquals("INR", generatedLine.getCurrency());

        assertEquals(
                0,
                new BigDecimal("90000.00").compareTo(
                        generatedLine.getLineTotal()
                )
        );

        // Verify final invoice amount
        assertEquals(
                0,
                new BigDecimal("90000.00").compareTo(
                        generatedInvoice.getAmount()
                )
        );

        verify(runRepository, times(1))
                .save(any(RecurringInvoiceRun.class));
    }

    @Test
    void shouldNotGenerateDuplicateInvoiceForSameMonth() {

        RecurringInvoiceTemplate template =
                new RecurringInvoiceTemplate();

        template.setTenantId(tenantId);
        template.setCustomerName("ABC Supplies");
        template.setCurrency("INR");
        template.setIssueDay(4);

        RecurringInvoiceTemplateLine line =
                new RecurringInvoiceTemplateLine();

        line.setDescription("Laptop");
        line.setQuantity(new BigDecimal("2"));
        line.setUnitPrice(new BigDecimal("50000"));
        line.setDiscountPercent(new BigDecimal("10"));

        template.addLine(line);

        RecurringInvoiceTemplateRepository templateRepository =
                mock(RecurringInvoiceTemplateRepository.class);

        RecurringInvoiceRunRepository runRepository =
                mock(RecurringInvoiceRunRepository.class);

        InvoiceRepository invoiceRepository =
                mock(InvoiceRepository.class);

        InvoiceNumberGenerator invoiceNumberGenerator =
                mock(InvoiceNumberGenerator.class);

        when(templateRepository.findAll())
                .thenReturn(List.of(template));

        when(runRepository.existsByTemplateIdAndBillingPeriod(
                any(), eq("2026-12")))
                .thenReturn(true);

        RecurringInvoiceGenerationService service =
                new RecurringInvoiceGenerationService(
                        templateRepository,
                        runRepository,
                        invoiceRepository,
                        new InvoiceCalculationService(),
                        invoiceNumberGenerator
                );

        int generated = service.processDueTemplates(
                LocalDate.of(2026, 12, 4)
        );

        assertEquals(0, generated);

        verify(invoiceRepository, never())
                .save(any(Invoice.class));

        verify(runRepository, never())
                .save(any(RecurringInvoiceRun.class));

        verify(invoiceNumberGenerator, never())
                .nextNumber(any(UUID.class), anyString());
    }

    @Test
    void shouldGenerateInvoiceOnLastDayOfFebruaryWhenIssueDayIs31() {

        RecurringInvoiceTemplate template =
                new RecurringInvoiceTemplate();

        template.setTenantId(tenantId);
        template.setCustomerName("ABC Supplies");
        template.setCurrency("INR");
        template.setIssueDay(31);

        RecurringInvoiceTemplateLine line =
                new RecurringInvoiceTemplateLine();

        line.setDescription("Laptop");
        line.setQuantity(new BigDecimal("1"));
        line.setUnitPrice(new BigDecimal("50000"));
        line.setDiscountPercent(new BigDecimal("0"));

        template.addLine(line);

        RecurringInvoiceTemplateRepository templateRepository =
                mock(RecurringInvoiceTemplateRepository.class);

        RecurringInvoiceRunRepository runRepository =
                mock(RecurringInvoiceRunRepository.class);

        InvoiceRepository invoiceRepository =
                mock(InvoiceRepository.class);

        InvoiceNumberGenerator invoiceNumberGenerator =
                mock(InvoiceNumberGenerator.class);

        when(templateRepository.findAll())
                .thenReturn(List.of(template));

        when(runRepository.existsByTemplateIdAndBillingPeriod(
                any(), eq("2026-02")))
                .thenReturn(false);

        when(invoiceNumberGenerator.nextNumber(tenantId, "2026"))
                .thenReturn(124);

        when(invoiceRepository.save(any(Invoice.class)))
                .thenAnswer(invocation -> {
                    Invoice invoice = invocation.getArgument(0);
                    invoice.setId(102L);
                    return invoice;
                });

        RecurringInvoiceGenerationService service =
                new RecurringInvoiceGenerationService(
                        templateRepository,
                        runRepository,
                        invoiceRepository,
                        new InvoiceCalculationService(),
                        invoiceNumberGenerator
                );

        int generated = service.processDueTemplates(
                LocalDate.of(2026, 2, 28)
        );

        assertEquals(1, generated);

        ArgumentCaptor<Invoice> invoiceCaptor =
                ArgumentCaptor.forClass(Invoice.class);

        verify(invoiceRepository, times(1))
                .save(invoiceCaptor.capture());

        Invoice generatedInvoice = invoiceCaptor.getValue();

        assertEquals("INR", generatedInvoice.getCurrency());
        assertEquals(1, generatedInvoice.getLines().size());

        assertEquals(
                0,
                new BigDecimal("50000.00").compareTo(
                        generatedInvoice.getAmount()
                )
        );
    }
}
