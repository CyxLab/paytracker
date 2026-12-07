# PayTrack Release Notes

## CR-1: Recurring Monthly Invoices

### What changes

PayTrack will support recurring monthly invoice templates for customers. Users can configure a customer, invoice line items, and a preferred issue day of the month. The system will automatically generate invoices on the scheduled date using server-side invoice calculations. Existing customer validation, authorization, and purchase order (PO) business rules will remain applicable.

### Effort

Estimated effort: 2–3 development days, covering database changes, backend scheduling logic, API integration, frontend template configuration, automated testing, and deployment verification.

### Risk

Medium risk. Potential risks include duplicate invoice generation, incorrect scheduling dates, month-end date handling, scheduler downtime, and invalid or exhausted PO balances. These risks will be addressed through duplicate-prevention checks, date validation, automated tests, error handling, and reuse of existing invoice and PO validation logic.