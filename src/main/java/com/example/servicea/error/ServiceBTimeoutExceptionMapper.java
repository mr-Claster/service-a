package com.example.servicea.error;

import com.example.servicea.correlation.CorrelationIdFilter;
import com.example.servicea.model.ErrorResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

@Provider
public class ServiceBTimeoutExceptionMapper implements ExceptionMapper<TimeoutException> {

    private static final Logger LOG = Logger.getLogger(ServiceBTimeoutExceptionMapper.class);

    @Override
    public Response toResponse(TimeoutException exception) {
        String correlationId = currentCorrelationId();
        LOG.warnf(exception, "Service B call timed out; returning 503");
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                .entity(new ErrorResponse("service-b-unavailable", correlationId))
                .build();
    }

    private static String currentCorrelationId() {
        Object value = MDC.get(CorrelationIdFilter.MDC_KEY);
        return value == null ? "unknown" : value.toString();
    }
}
