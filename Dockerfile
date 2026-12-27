FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/target/spring-app-0.0.1-SNAPSHOT.jar app.jar
ARG APP_VERSION=v1
ENV APP_VERSION=${APP_VERSION}
EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["java","-jar","/app/app.jar"]
