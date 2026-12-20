package com.example.servicea.model;

public record ServiceBMessage(String service, String message, String correlationId) {
}
