package com.productdesk.exception;

/** Thrown when return quantity is invalid or more than the remaining quantity. */
public class QuantityExceededException extends ReturnException {
    public QuantityExceededException(String message) {
        super(message);
    }
}
