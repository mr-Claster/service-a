package com.example.servicea.client;

public class ServiceBCallException extends RuntimeException {

    public ServiceBCallException(String message) {
        super(message);
    }

    public ServiceBCallException(String message, Throwable cause) {
        super(message, cause);
    }
}
