package com.productdesk.exception;

/** Wraps SQLException so upper layers do not depend on JDBC classes. */
public class DatabaseException extends ReturnException {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
