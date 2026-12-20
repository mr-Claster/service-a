package com.example.servicea.client;

import com.example.servicea.model.ServiceBMessage;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/api")
@RegisterRestClient(configKey = "service-b")
@RegisterClientHeaders(CorrelationIdClientHeadersFactory.class)
public interface ServiceBClient {

    @GET
    @Path("/message")
    @Produces(MediaType.APPLICATION_JSON)
    ServiceBMessage getMessage();
}
