package com.example.servicea.api;

import com.example.servicea.client.ServiceBCaller;
import com.example.servicea.correlation.CorrelationIdFilter;
import com.example.servicea.model.CombinedResponse;
import com.example.servicea.model.ServiceBMessage;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

@Path("/api/combined")
public class CombinedResource {

    private static final Logger LOG = Logger.getLogger(CombinedResource.class);

    private final ServiceBCaller serviceBCaller;

    public CombinedResource(ServiceBCaller serviceBCaller) {
        this.serviceBCaller = serviceBCaller;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public CombinedResponse combined() {
        String correlationId = String.valueOf(MDC.get(CorrelationIdFilter.MDC_KEY));
        LOG.info("Serving /api/combined");
        ServiceBMessage downstream = serviceBCaller.fetchMessage();
        return new CombinedResponse("service-a", "ping", downstream, correlationId);
    }
}
