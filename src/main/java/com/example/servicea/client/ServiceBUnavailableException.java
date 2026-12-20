package com.example.servicea.client;

/**
 * Retryable Service B failure: timeout, connection error, or HTTP 5xx.
 */
public class ServiceBUnavailableException extends ServiceBCallException {

    public ServiceBUnavailableException(String message) {
        super(message);
    }

    public ServiceBUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
