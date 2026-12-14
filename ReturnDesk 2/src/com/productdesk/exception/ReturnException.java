package com.productdesk.exception;

/** Base class of all our custom (checked) exceptions. */
public class ReturnException extends Exception {
    public ReturnException(String message) {
        super(message);
    }

    public ReturnException(String message, Throwable cause) {
        super(message, cause);
    }
}
