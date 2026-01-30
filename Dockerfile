# Build stage
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Cache deps first (faster rebuilds on Render)
COPY pom.xml .
RUN mvn -q -e -DskipTests dependency:go-offline

# Build the app
COPY src ./src
RUN mvn -q -DskipTests package

# Runtime stage
FROM eclipse-temurin:17-jre
WORKDIR /app

# Render sets $PORT at runtime; make Spring Boot listen on it
ENV SERVER_PORT=8080
EXPOSE 8080

# Copy the built jar (single artifact in target/)
COPY --from=build /app/target/*.jar /app/app.jar

# Use $PORT if provided by Render, otherwise fall back to 8080
CMD ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
