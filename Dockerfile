FROM gradle:9.8.2-jdk25-noble AS build
COPY  . /app
WORKDIR /app
RUN ./gradlew bootJar copyNewRelic

FROM eclipse-temurin:25-jre-noble
EXPOSE 8080
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
RUN mkdir /app
COPY --from=build /app/build/libs/asset-service.jar /app/asset-service.jar
COPY --from=build /app/build/newrelic/newrelic.jar /app/newrelic.jar
COPY --from=build /app/build/newrelic/newrelic.yml /app/newrelic.yml
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=production","-javaagent:/app/newrelic.jar","/app/asset-service.jar"]
