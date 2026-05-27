# Stage 1: Build stage
FROM maven:3.9.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY release-service/pom.xml release-service/
RUN mvn dependency:go-offline -B -pl release-service
COPY release-service/src release-service/src
RUN mvn clean package -DskipTests -pl release-service

# Stage 2: Runtime stage
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/release-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
