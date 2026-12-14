FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -B clean package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN mkdir -p /data && chown 10001:10001 /data /app
COPY --from=build /app/target/fitplan-1.0-SNAPSHOT.jar /app/fitplan.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/fitplan.jar"]
