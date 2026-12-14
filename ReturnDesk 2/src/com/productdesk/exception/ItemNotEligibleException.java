package com.productdesk.exception;

/** Thrown when the product is not returnable (eligibility rule). */
public class ItemNotEligibleException extends ReturnException {
    public ItemNotEligibleException(String message) {
        super(message);
    }
}
