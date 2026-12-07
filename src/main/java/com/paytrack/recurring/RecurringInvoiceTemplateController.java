
package com.paytrack.recurring;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recurring-invoices")
public class RecurringInvoiceTemplateController {

    private final RecurringInvoiceTemplateService service;

    public RecurringInvoiceTemplateController(
            RecurringInvoiceTemplateService service) {
        this.service = service;
    }

    @PostMapping("/templates")
    @ResponseStatus(HttpStatus.CREATED)
    public RecurringInvoiceTemplateResponse createTemplate(
            @RequestBody RecurringInvoiceTemplateRequest request) {

        return service.createTemplate(request);
    }
}
