# syntax=docker/dockerfile:1

FROM maven:3.9.11-eclipse-temurin-25 AS build
WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

COPY src src
RUN ./mvnw --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /deployments

RUN groupadd --system --gid 1001 quarkus \
 && useradd --system --uid 1001 --gid quarkus --home-dir /deployments --shell /usr/sbin/nologin quarkus

# Separate layers so dependency changes do not invalidate the application layer.
COPY --from=build --chown=quarkus:quarkus /workspace/target/quarkus-app/lib/ ./lib/
COPY --from=build --chown=quarkus:quarkus /workspace/target/quarkus-app/*.jar ./
COPY --from=build --chown=quarkus:quarkus /workspace/target/quarkus-app/app/ ./app/
COPY --from=build --chown=quarkus:quarkus /workspace/target/quarkus-app/quarkus/ ./quarkus/

ENV JAVA_TOOL_OPTIONS="-Djava.util.logging.manager=org.jboss.logmanager.LogManager"
ENV QUARKUS_HTTP_HOST=0.0.0.0
ENV QUARKUS_HTTP_PORT=8080

EXPOSE 8080
USER quarkus
ENTRYPOINT ["java", "-jar", "/deployments/quarkus-run.jar"]
