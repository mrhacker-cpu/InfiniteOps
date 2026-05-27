# Stage 1: Build stage
FROM maven:3.9.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY deployment-service/pom.xml deployment-service/
RUN mvn dependency:go-offline -B -pl deployment-service
COPY deployment-service/src deployment-service/src
RUN mvn clean package -DskipTests -pl deployment-service

# Stage 2: Runtime stage
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/deployment-service/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
