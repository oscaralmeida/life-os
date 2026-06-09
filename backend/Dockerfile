FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY backend/pom.xml ./
RUN mvn -q dependency:go-offline -B
COPY backend/src ./src
# Contrato OpenAPI (pom.xml referencia ../specs/001-lifeos-tasks-goals/contracts)
COPY specs/001-lifeos-tasks-goals/contracts /specs/001-lifeos-tasks-goals/contracts
RUN mvn -q package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
