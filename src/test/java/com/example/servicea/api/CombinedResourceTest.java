package com.example.servicea.api;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.emptyOrNullString;

import com.example.servicea.correlation.CorrelationIdFilter;
import com.example.servicea.support.WireMockTestResource;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@QuarkusTestResource(value = WireMockTestResource.class, restrictToAnnotatedClass = true)
class CombinedResourceTest {

    private static final String SERVICE_B_BODY = """
            {"service":"service-b","message":"pong","correlationId":"from-b"}
            """;

    @BeforeEach
    void resetWireMock() {
        WireMockTestResource.server().resetAll();
    }

    @Test
    void combinedReturnsServiceAAndServiceBPayload() {
        stubServiceBSuccess();

        given()
                .when()
                .get("/api/combined")
                .then()
                .statusCode(200)
                .body("service", equalTo("service-a"))
                .body("message", equalTo("ping"))
                .body("downstream.service", equalTo("service-b"))
                .body("downstream.message", equalTo("pong"))
                .body("correlationId", not(emptyOrNullString()));
    }

    @Test
    void propagatesInboundCorrelationIdToServiceB() {
        stubServiceBSuccess();
        String correlationId = "test-correlation-id-123";

        given()
                .header(CorrelationIdFilter.HEADER, correlationId)
                .when()
                .get("/api/combined")
                .then()
                .statusCode(200)
                .header(CorrelationIdFilter.HEADER, equalTo(correlationId))
                .body("correlationId", equalTo(correlationId));

        WireMockTestResource.server().verify(getRequestedFor(urlEqualTo("/api/message"))
                .withHeader(CorrelationIdFilter.HEADER, com.github.tomakehurst.wiremock.client.WireMock.equalTo(correlationId)));
    }

    @Test
    void generatesCorrelationIdWhenMissing() {
        stubServiceBSuccess();

        String generatedId = given()
                .when()
                .get("/api/combined")
                .then()
                .statusCode(200)
                .header(CorrelationIdFilter.HEADER, notNullValue())
                .header(CorrelationIdFilter.HEADER, not(emptyOrNullString()))
                .extract()
                .header(CorrelationIdFilter.HEADER);

        WireMockTestResource.server().verify(getRequestedFor(urlEqualTo("/api/message"))
                .withHeader(CorrelationIdFilter.HEADER, com.github.tomakehurst.wiremock.client.WireMock.equalTo(generatedId)));

        given()
                .when()
                .get("/api/combined")
                .then()
                .statusCode(200)
                .header(CorrelationIdFilter.HEADER, is(not(equalTo(generatedId))));
    }

    @Test
    void retriesThenSucceedsWhenServiceBRecovers() {
        WireMockTestResource.server().stubFor(get(urlEqualTo("/api/message"))
                .inScenario("recover")
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second-attempt"));
        WireMockTestResource.server().stubFor(get(urlEqualTo("/api/message"))
                .inScenario("recover")
                .whenScenarioStateIs("second-attempt")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("third-attempt"));
        WireMockTestResource.server().stubFor(get(urlEqualTo("/api/message"))
                .inScenario("recover")
                .whenScenarioStateIs("third-attempt")
                .willReturn(jsonSuccess()));

        given()
                .when()
                .get("/api/combined")
                .then()
                .statusCode(200)
                .body("downstream.message", equalTo("pong"));
    }

    @Test
    void returns503WhenServiceBKeepsFailing() {
        WireMockTestResource.server().stubFor(get(urlEqualTo("/api/message"))
                .willReturn(aResponse().withStatus(503)));

        given()
                .header(CorrelationIdFilter.HEADER, "failure-correlation")
                .when()
                .get("/api/combined")
                .then()
                .statusCode(503)
                .header(CorrelationIdFilter.HEADER, equalTo("failure-correlation"))
                .body("error", equalTo("service-b-unavailable"))
                .body("correlationId", equalTo("failure-correlation"));
    }

    @Test
    void returns503WhenServiceBReturns4xx() {
        WireMockTestResource.server().stubFor(get(urlEqualTo("/api/message"))
                .willReturn(aResponse().withStatus(404)));

        given()
                .when()
                .get("/api/combined")
                .then()
                .statusCode(503)
                .body("error", equalTo("service-b-unavailable"))
                .body("correlationId", not(emptyOrNullString()));
    }

    @Test
    void returns503WhenServiceBTimesOut() {
        WireMockTestResource.server().stubFor(get(urlEqualTo("/api/message"))
                .willReturn(jsonSuccess().withFixedDelay(2000)));

        given()
                .when()
                .get("/api/combined")
                .then()
                .statusCode(503)
                .body("error", equalTo("service-b-unavailable"))
                .body("correlationId", not(emptyOrNullString()));
    }

    @Test
    void returns503WhenServiceBConnectionFails() {
        WireMockTestResource.server().stubFor(get(urlEqualTo("/api/message"))
                .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

        given()
                .when()
                .get("/api/combined")
                .then()
                .statusCode(503)
                .body("error", equalTo("service-b-unavailable"));
    }

    private static void stubServiceBSuccess() {
        WireMockTestResource.server().stubFor(get(urlEqualTo("/api/message")).willReturn(jsonSuccess()));
    }

    private static com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder jsonSuccess() {
        return aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(SERVICE_B_BODY);
    }
}
