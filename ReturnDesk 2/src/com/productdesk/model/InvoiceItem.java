package com.productdesk.model;

public class InvoiceItem {
    private int invoiceItemId;
    private int productId;
    private String productName;
    private boolean returnable;
    private int quantity;       // purchased quantity
    private double unitPrice;
    private int usedQuantity;   // already returned OR reserved by pending/approved requests

    public InvoiceItem(int invoiceItemId, int productId, String productName, boolean returnable,
                       int quantity, double unitPrice, int usedQuantity) {
        this.invoiceItemId = invoiceItemId;
        this.productId = productId;
        this.productName = productName;
        this.returnable = returnable;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.usedQuantity = usedQuantity;
    }

    /** Constructor used while creating a brand-new invoice. */
    public InvoiceItem(int productId, int quantity, double unitPrice) {
        this(0, productId, "", true, quantity, unitPrice, 0);
    }

    public int getRemainingQuantity() {
        return quantity - usedQuantity;
    }

    public int getInvoiceItemId() { return invoiceItemId; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public boolean isReturnable() { return returnable; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public int getUsedQuantity() { return usedQuantity; }
}
