package com.example.servicea.client;

import com.example.servicea.model.ServiceBMessage;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.temporal.ChronoUnit;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class ServiceBCaller {

    private static final Logger LOG = Logger.getLogger(ServiceBCaller.class);

    private final ServiceBClient client;

    @Inject
    public ServiceBCaller(@RestClient ServiceBClient client) {
        this.client = client;
    }

    @Timeout(value = 2, unit = ChronoUnit.SECONDS)
    @Retry(maxRetries = 2, delay = 100, retryOn = ServiceBUnavailableException.class)
    public ServiceBMessage fetchMessage() {
        try {
            ServiceBMessage message = client.getMessage();
            if (message == null || isBlank(message.service()) || isBlank(message.message())) {
                throw new ServiceBUnavailableException("Service B returned an incomplete payload");
            }
            LOG.debugf("Received message from Service B: %s", message.message());
            return message;
        } catch (WebApplicationException ex) {
            throw mapHttpFailure(ex);
        } catch (ProcessingException ex) {
            throw new ServiceBUnavailableException("Service B is unreachable or timed out", ex);
        }
    }

    private static ServiceBCallException mapHttpFailure(WebApplicationException ex) {
        int status = statusOf(ex);
        if (status >= 500 || status <= 0) {
            return new ServiceBUnavailableException("Service B returned HTTP " + status, ex);
        }
        return new ServiceBCallException("Service B returned HTTP " + status, ex);
    }

    private static int statusOf(WebApplicationException ex) {
        Response response = ex.getResponse();
        return response == null ? -1 : response.getStatus();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
