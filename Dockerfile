FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src src
RUN mvn -q clean package -DskipTests
FROM eclipse-temurin:21-jre
RUN useradd --system --uid 10001 spring
USER spring
WORKDIR /app
COPY --from=build /workspace/target/api-monetization-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","app.jar"]
