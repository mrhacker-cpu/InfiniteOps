# Stage 1: Build stage
FROM maven:3.9.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY audit-service/pom.xml audit-service/
RUN mvn dependency:go-offline -B -pl audit-service
COPY audit-service/src audit-service/src
RUN mvn clean package -DskipTests -pl audit-service

# Stage 2: Runtime stage
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/audit-service/target/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
