
package com.paytrack.recurring;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.paytrack.security.TenantContext;

@Service
public class RecurringInvoiceTemplateService {

    private final RecurringInvoiceTemplateRepository templateRepository;

    public RecurringInvoiceTemplateService(
            RecurringInvoiceTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    @Transactional
    public RecurringInvoiceTemplateResponse createTemplate(
            RecurringInvoiceTemplateRequest request) {

        RecurringInvoiceTemplate template = new RecurringInvoiceTemplate();

        // Tenant comes from the authenticated user, never from the request.
        template.setTenantId(TenantContext.get());

        template.setCustomerName(request.customerName());
        template.setCurrency(request.currency());
        template.setIssueDay(request.issueDay());
        template.setActive(true);
        template.setCreatedAt(LocalDateTime.now());

        if (request.lines() != null) {
            for (RecurringInvoiceTemplateRequest.LineRequest requestLine
                    : request.lines()) {

                RecurringInvoiceTemplateLine line =
                        new RecurringInvoiceTemplateLine();

                line.setDescription(requestLine.description());
                line.setQuantity(requestLine.quantity());
                line.setUnitPrice(requestLine.unitPrice());
                line.setDiscountPercent(requestLine.discountPercent());

                template.addLine(line);
            }
        }

        RecurringInvoiceTemplate saved =
                templateRepository.save(template);

        return toResponse(saved);
    }

    private RecurringInvoiceTemplateResponse toResponse(
            RecurringInvoiceTemplate template) {

        List<RecurringInvoiceTemplateResponse.LineResponse> lines =
                template.getLines().stream()
                        .map(line ->
                                new RecurringInvoiceTemplateResponse.LineResponse(
                                        line.getDescription(),
                                        line.getQuantity(),
                                        line.getUnitPrice(),
                                        line.getDiscountPercent()
                                ))
                        .toList();

        return new RecurringInvoiceTemplateResponse(
                template.getId(),
                template.getCustomerName(),
                template.getCurrency(),
                template.getIssueDay(),
                template.isActive(),
                lines
        );
    }

    public List<RecurringInvoiceTemplate> getAllTemplates() {
        return templateRepository.findAllByTenantId(TenantContext.get());
    }

    public RecurringInvoiceTemplate getTemplateById(Long id) {
        return templateRepository.findByIdAndTenantId(
                id, TenantContext.get()
        ).orElseThrow(() ->
                new RuntimeException(
                        "Recurring invoice template not found with ID: " + id));
    }

    @Transactional
    public void deleteTemplate(Long id) {
        RecurringInvoiceTemplate template = getTemplateById(id);
        templateRepository.delete(template);
    }
}
