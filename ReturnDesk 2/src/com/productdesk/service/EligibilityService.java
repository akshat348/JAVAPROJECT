package com.productdesk.service;

import com.productdesk.exception.ItemNotEligibleException;
import com.productdesk.exception.QuantityExceededException;
import com.productdesk.exception.ReturnException;
import com.productdesk.exception.ReturnWindowExpiredException;
import com.productdesk.model.Invoice;
import com.productdesk.model.InvoiceItem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** All business RULES live here (deadline, quantity, eligibility). */
public class EligibilityService {

    /** Return window in days from the purchase date. Change this one number to change the policy. */
    public static final int RETURN_WINDOW_DAYS = 30;

    public void validate(Invoice invoice, InvoiceItem item, int requestedQty, LocalDate requestDate)
            throws ReturnException {

        // Rule 1: quantity must be positive
        if (requestedQty <= 0) {
            throw new QuantityExceededException("Return quantity must be greater than zero.");
        }

        // Rule 2: product must be returnable
        if (!item.isReturnable()) {
            throw new ItemNotEligibleException(
                    "'" + item.getProductName() + "' is a non-returnable product.");
        }

        // Rule 3: return deadline
        long daysSincePurchase = ChronoUnit.DAYS.between(invoice.getPurchaseDate(), requestDate);
        if (daysSincePurchase > RETURN_WINDOW_DAYS) {
            throw new ReturnWindowExpiredException("Return window expired. Purchased " + daysSincePurchase
                    + " days ago, allowed only " + RETURN_WINDOW_DAYS + " days.");
        }

        // Rule 4: available quantity (purchased - already returned/reserved)
        if (requestedQty > item.getRemainingQuantity()) {
            throw new QuantityExceededException("Only " + item.getRemainingQuantity()
                    + " unit(s) can still be returned for this item (you asked for " + requestedQty + ").");
        }
    }
}
