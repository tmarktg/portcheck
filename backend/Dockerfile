# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app
RUN groupadd -r portcheck && useradd -r -g portcheck portcheck
COPY --from=build /build/target/*.jar app.jar
USER portcheck
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
