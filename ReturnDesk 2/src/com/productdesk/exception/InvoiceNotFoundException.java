package com.productdesk.exception;

/** Thrown when the invoice number does not exist. */
public class InvoiceNotFoundException extends ReturnException {
    public InvoiceNotFoundException(String message) {
        super(message);
    }
}
