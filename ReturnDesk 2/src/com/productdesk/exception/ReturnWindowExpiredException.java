package com.productdesk.exception;

/** Thrown when the return deadline has passed. */
public class ReturnWindowExpiredException extends ReturnException {
    public ReturnWindowExpiredException(String message) {
        super(message);
    }
}
