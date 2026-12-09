FROM maven:3.8.8-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY pom.xml .
# Pre-download dependencies to optimize cached Docker layers
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/skillforge-backend-0.0.1-SNAPSHOT.jar app.jar
COPY start.sh /app/start.sh
RUN sed -i 's/\r$//' /app/start.sh && chmod +x /app/start.sh
EXPOSE 8081
ENTRYPOINT ["/app/start.sh"]
