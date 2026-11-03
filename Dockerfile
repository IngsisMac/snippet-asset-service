FROM gradle:9.8.2-jdk25-noble AS build
COPY  . /app
WORKDIR /app
RUN ./gradlew bootJar

FROM eclipse-temurin:25-jre-noble
EXPOSE 8080
RUN mkdir /app
COPY --from=build /app/build/libs/asset-service.jar /app/asset-service.jar
COPY newrelic/newrelic.jar /app/newrelic.jar
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=production","-javaagent:/app/newrelic.jar","/app/asset-service.jar"]