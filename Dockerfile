FROM eclipse-temurin:25-jdk-alpine
WORKDIR /app

# Das JAR enthält jetzt bereits das Frontend
COPY build/libs/*-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]