FROM --platform=linux/amd64 eclipse-temurin:25-jdk-alpine
WORKDIR /app

COPY build/libs/*-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]