package com.productdesk.service;

import com.productdesk.dao.ProductDAO;
import com.productdesk.dao.ResolutionDAO;
import com.productdesk.dao.ReturnRequestDAO;
import com.productdesk.exception.InvalidStatusException;
import com.productdesk.exception.ItemNotOnInvoiceException;
import com.productdesk.exception.ReturnException;
import com.productdesk.model.Invoice;
import com.productdesk.model.InvoiceItem;
import com.productdesk.model.ReturnRequest;
import com.productdesk.model.ReturnStatus;

import java.time.LocalDate;
import java.util.List;

/** Workflow of a return: create -> approve/reject -> refund/exchange. */
public class ReturnService {
    private final InvoiceService invoiceService = new InvoiceService();
    private final EligibilityService eligibilityService = new EligibilityService();
    private final ReturnRequestDAO requestDAO = new ReturnRequestDAO();
    private final ResolutionDAO resolutionDAO = new ResolutionDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public ReturnRequest createRequest(String invoiceNumber, int invoiceItemId, int qty, String reason)
            throws ReturnException {

        Invoice invoice = invoiceService.getInvoice(invoiceNumber);   // may throw InvoiceNotFound

        InvoiceItem selected = null;
        for (InvoiceItem item : invoice.getItems()) {
            if (item.getInvoiceItemId() == invoiceItemId) {
                selected = item;
                break;
            }
        }
        if (selected == null) {
            throw new ItemNotOnInvoiceException(
                    "Item ID " + invoiceItemId + " does not belong to invoice " + invoiceNumber + ".");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new ReturnException("Return reason cannot be empty.");
        }

        LocalDate today = LocalDate.now();
        eligibilityService.validate(invoice, selected, qty, today);   // throws if any rule fails

        ReturnRequest request = new ReturnRequest();
        request.setInvoiceItemId(invoiceItemId);
        request.setRequestDate(today);
        request.setRequestedQuantity(qty);
        request.setReason(reason.trim());
        request.setStatus(ReturnStatus.PENDING);
        request.setReturnId(requestDAO.insert(request));
        return request;
    }

    public List<ReturnRequest> listByStatus(ReturnStatus status) throws ReturnException {
        return requestDAO.findByStatus(status);
    }

    public void approve(int returnId) throws ReturnException {
        ReturnRequest r = loadWithStatus(returnId, ReturnStatus.PENDING);
        requestDAO.updateDecision(r.getReturnId(), ReturnStatus.APPROVED, "Approved");
    }

    public void reject(int returnId, String reason) throws ReturnException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new ReturnException("A rejection reason is required.");
        }
        ReturnRequest r = loadWithStatus(returnId, ReturnStatus.PENDING);
        requestDAO.updateDecision(r.getReturnId(), ReturnStatus.REJECTED, reason.trim());
    }

    /** Refund amount = unit price x returned quantity. Returns the amount refunded. */
    public double refund(int returnId, String method, String referenceNo) throws ReturnException {
        ReturnRequest r = loadWithStatus(returnId, ReturnStatus.APPROVED);
        double amount = r.getUnitPrice() * r.getRequestedQuantity();
        resolutionDAO.completeRefund(returnId, amount, method, referenceNo);
        return amount;
    }

    public void exchange(int returnId, int replacementProductId, String notes) throws ReturnException {
        ReturnRequest r = loadWithStatus(returnId, ReturnStatus.APPROVED);
        if (productDAO.findById(replacementProductId) == null) {
            throw new ReturnException("Replacement product ID " + replacementProductId + " does not exist.");
        }
        resolutionDAO.completeExchange(returnId, replacementProductId, r.getRequestedQuantity(), notes);
    }

    public double previewRefund(int returnId) throws ReturnException {
        ReturnRequest r = loadWithStatus(returnId, ReturnStatus.APPROVED);
        return r.getUnitPrice() * r.getRequestedQuantity();
    }

    /** Loads a request and makes sure it is in the expected status. */
    private ReturnRequest loadWithStatus(int returnId, ReturnStatus expected) throws ReturnException {
        ReturnRequest r = requestDAO.findById(returnId);
        if (r == null) {
            throw new ReturnException("Return request #" + returnId + " does not exist.");
        }
        if (r.getStatus() != expected) {
            throw new InvalidStatusException("Request #" + returnId + " is " + r.getStatus()
                    + ", but this action needs status " + expected + ".");
        }
        return r;
    }
}
