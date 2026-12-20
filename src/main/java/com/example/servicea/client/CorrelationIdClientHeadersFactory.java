package com.example.servicea.client;

import com.example.servicea.correlation.CorrelationIdFilter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.ext.ClientHeadersFactory;
import org.jboss.logging.MDC;

@ApplicationScoped
public class CorrelationIdClientHeadersFactory implements ClientHeadersFactory {

    @Override
    public MultivaluedMap<String, String> update(
            MultivaluedMap<String, String> incomingHeaders,
            MultivaluedMap<String, String> clientOutgoingHeaders) {
        MultivaluedMap<String, String> headers = new MultivaluedHashMap<>();
        headers.putSingle(CorrelationIdFilter.HEADER, resolveCorrelationId(incomingHeaders));
        return headers;
    }

    private static String resolveCorrelationId(MultivaluedMap<String, String> incomingHeaders) {
        Object mdcValue = MDC.get(CorrelationIdFilter.MDC_KEY);
        if (mdcValue != null && !mdcValue.toString().isBlank()) {
            return mdcValue.toString();
        }
        if (incomingHeaders != null) {
            String inbound = incomingHeaders.getFirst(CorrelationIdFilter.HEADER);
            if (inbound != null && !inbound.isBlank()) {
                return inbound;
            }
        }
        return UUID.randomUUID().toString();
    }
}
