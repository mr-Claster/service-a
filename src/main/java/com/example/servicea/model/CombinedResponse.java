package com.example.servicea.model;

public record CombinedResponse(String service, String message, ServiceBMessage downstream, String correlationId) {
}
