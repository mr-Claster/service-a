package com.example.servicea.error;

import com.example.servicea.client.ServiceBCallException;
import com.example.servicea.correlation.CorrelationIdFilter;
import com.example.servicea.model.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

@Provider
public class ServiceBCallExceptionMapper implements ExceptionMapper<ServiceBCallException> {

    private static final Logger LOG = Logger.getLogger(ServiceBCallExceptionMapper.class);

    @Override
    public Response toResponse(ServiceBCallException exception) {
        String correlationId = currentCorrelationId();
        LOG.warnf(exception, "Service B call failed; returning 503");
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(new ErrorResponse("service-b-unavailable", correlationId))
                .build();
    }

    private static String currentCorrelationId() {
        Object value = MDC.get(CorrelationIdFilter.MDC_KEY);
        return value == null ? "unknown" : value.toString();
    }
}
