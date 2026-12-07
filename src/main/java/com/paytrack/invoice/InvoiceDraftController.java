
package com.paytrack.invoice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceDraftController {

    private final InvoiceDraftService invoiceDraftService;

    public InvoiceDraftController(
            InvoiceDraftService invoiceDraftService) {
        this.invoiceDraftService = invoiceDraftService;
    }

    @PostMapping("/draft")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceDraftResponse createDraft(
            @RequestBody InvoiceDraftRequest request) {

        return invoiceDraftService.createDraft(request);
    }
}
