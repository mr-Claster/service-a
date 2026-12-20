package com.example.servicea.health;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

/**
 * Readiness means this process can accept HTTP traffic.
 * Service B is intentionally excluded so scaling B to 0 still exercises
 * Service A's documented 503 behavior instead of taking A out of rotation.
 */
@Readiness
@ApplicationScoped
public class ApplicationReadinessCheck implements HealthCheck {

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.named("service-a")
                .withData("dependsOnServiceB", false)
                .up()
                .build();
    }
}
