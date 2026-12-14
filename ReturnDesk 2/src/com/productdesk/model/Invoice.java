package com.productdesk.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Invoice {
    private int invoiceId;
    private String invoiceNumber;
    private String customerName;
    private LocalDate purchaseDate;
    private List<InvoiceItem> items = new ArrayList<>();

    public Invoice(int invoiceId, String invoiceNumber, String customerName, LocalDate purchaseDate) {
        this.invoiceId = invoiceId;
        this.invoiceNumber = invoiceNumber;
        this.customerName = customerName;
        this.purchaseDate = purchaseDate;
    }

    public void addItem(InvoiceItem item) { items.add(item); }

    public int getInvoiceId() { return invoiceId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public String getCustomerName() { return customerName; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public List<InvoiceItem> getItems() { return items; }
}
