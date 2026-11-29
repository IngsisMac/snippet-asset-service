FROM gradle:9.8.2-jdk25-noble AS build
COPY  . /app
WORKDIR /app
RUN ./gradlew bootJar copyNewRelic

FROM eclipse-temurin:25-jre-noble
EXPOSE 8080
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
# Usuario sin privilegios; el agente escribe sus logs en /app/logs, así que /app es suyo.
RUN groupadd --system app && useradd --system --gid app --no-create-home app \
    && mkdir /app && chown app:app /app
COPY --from=build --chown=app:app /app/build/libs/asset-service.jar /app/asset-service.jar
COPY --from=build --chown=app:app /app/build/newrelic/newrelic.jar /app/newrelic.jar
COPY --from=build --chown=app:app /app/build/newrelic/newrelic.yml /app/newrelic.yml
USER app
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=production","-javaagent:/app/newrelic.jar","/app/asset-service.jar"]
