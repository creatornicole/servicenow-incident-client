#lade base image
FROM eclipse-temurin:25-jdk-alpine

#definiere workdir
WORKDIR /app

#packe alle .jar's rein
COPY build/libs/*-SNAPSHOT.jar app.jar

#Port 8080 freigeben
EXPOSE 8080

#zum starten
ENTRYPOINT ["java", "-jar", "app.jar"]