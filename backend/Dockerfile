# Stage 1: build the jar
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
# application.properties is git-ignored, so build from the example file.
# docker-compose.yml overrides the real values with environment variables.
RUN cp src/main/resources/application-example.properties src/main/resources/application.properties \
 && mvn -B clean package -DskipTests

# Stage 2: run it
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
