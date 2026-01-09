# Stage 1: Runtime - Spring Boot serviert Frontend direkt
FROM eclipse-temurin:25-jdk-alpine
WORKDIR /app

# Backend JAR kopieren
COPY build/libs/*-SNAPSHOT.jar app.jar

# Gebautes Frontend direkt kopieren (kein npm Build mehr!)
COPY frontend/frontendRest/dist/frontendRest ./frontend

# Frontend ins JAR packen
RUN apk add --no-cache zip && \
    cd frontend && \
    zip -r /app/app.jar * && \
    cd /app && \
    rm -rf frontend

# Port freigeben
EXPOSE 8080

# Starten
ENTRYPOINT ["java", "-jar", "app.jar"]