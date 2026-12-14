package com.productdesk.exception;

/** Thrown when an action is not allowed for the request's current status. */
public class InvalidStatusException extends ReturnException {
    public InvalidStatusException(String message) {
        super(message);
    }
}
