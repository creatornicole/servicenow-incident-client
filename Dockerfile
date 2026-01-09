# Stage 1: Build Angular Frontend mit Node 22
FROM node:22-alpine AS frontend-build
WORKDIR /app/frontend
COPY frontend/frontendREST/package*.json ./
RUN npm ci
COPY frontend/frontendREST/ ./
RUN npm run build

# Stage 2: Runtime - Spring Boot serviert Frontend direkt
FROM eclipse-temurin:25-jdk-alpine
WORKDIR /app

COPY build/libs/*-SNAPSHOT.jar app.jar

# WICHTIG: Pfad ist dist/frontendRest (mit großem R)
COPY --from=frontend-build /app/frontend/dist/frontendRest ./frontend
RUN apk add --no-cache zip && \
    cd frontend && \
    zip -r /app/app.jar * && \
    cd /app && \
    rm -rf frontend

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]