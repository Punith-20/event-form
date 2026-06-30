package com.eventreg.exception;

/**
 * Custom exception class for the Event Registration System.
 * Demonstrates the use of custom exception classes and exception propagation.
 */
public class EventRegistrationException extends Exception {
    public EventRegistrationException(String message) {
        super(message);
    }

    public EventRegistrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
