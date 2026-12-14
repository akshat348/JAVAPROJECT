package com.productdesk.model;

import java.time.LocalDate;

public class ReturnRequest {
    private int returnId;
    private int invoiceItemId;
    private String invoiceNumber;
    private String productName;
    private double unitPrice;
    private LocalDate requestDate;
    private int requestedQuantity;
    private String reason;
    private ReturnStatus status;
    private String decisionReason;
    private double refundAmount;   // 0 unless refunded

    public ReturnRequest() { }

    public int getReturnId() { return returnId; }
    public void setReturnId(int returnId) { this.returnId = returnId; }
    public int getInvoiceItemId() { return invoiceItemId; }
    public void setInvoiceItemId(int invoiceItemId) { this.invoiceItemId = invoiceItemId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public int getRequestedQuantity() { return requestedQuantity; }
    public void setRequestedQuantity(int requestedQuantity) { this.requestedQuantity = requestedQuantity; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public ReturnStatus getStatus() { return status; }
    public void setStatus(ReturnStatus status) { this.status = status; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
    public double getRefundAmount() { return refundAmount; }
    public void setRefundAmount(double refundAmount) { this.refundAmount = refundAmount; }

    @Override
    public String toString() {
        return String.format("#%d | %s | %s | Qty %d | %s | %s",
                returnId, invoiceNumber, productName, requestedQuantity, status, reason);
    }
}
