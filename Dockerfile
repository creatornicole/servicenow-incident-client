# Stage 1: Build Angular Frontend mit Node 22
FROM node:22-alpine AS frontend-build
WORKDIR /app/frontend
COPY frontend/frontendREST/package*.json ./

# npm 11.6.2 ist bereits in Node 22 enthalten, aber sicherheitshalber:
RUN npm install -g npm@11.6.2

RUN npm ci
COPY frontend/frontendREST/ ./
RUN npm run build

# Stage 2: Runtime - Spring Boot serviert Frontend direkt
FROM eclipse-temurin:25-jdk-alpine
WORKDIR /app

# Backend JAR kopieren
COPY build/libs/*-SNAPSHOT.jar app.jar

# Frontend ins JAR packen
COPY --from=frontend-build /app/frontend/dist/frontend-rest ./frontend
RUN apk add --no-cache zip && \
    cd frontend && \
    zip -r /app/app.jar * && \
    cd /app && \
    rm -rf frontend

# Port freigeben
EXPOSE 8080

# Starten
ENTRYPOINT ["java", "-jar", "app.jar"]