# Basis-Image: Verwende ein Java 21 Image
FROM eclipse-temurin:21-jdk AS builder

# Setze das Arbeitsverzeichnis im Container
WORKDIR /app

# Kopiere den gesamten Projektcode in den Container
COPY . .

# Baue das Projekt
RUN ./gradlew build --no-daemon

# Laufzeit-Image
FROM eclipse-temurin:21-jre

# Setze das Arbeitsverzeichnis für die Laufzeit
WORKDIR /app

# Kopiere das gebaute JAR aus der Builder-Stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Freigabe eines Ports (anpassbar)
EXPOSE 8080

# Starte die Anwendung
ENTRYPOINT ["java", "-jar", "app.jar"]
