package com.productdesk.exception;

/** Thrown when the selected item is not part of the invoice. */
public class ItemNotOnInvoiceException extends ReturnException {
    public ItemNotOnInvoiceException(String message) {
        super(message);
    }
}
