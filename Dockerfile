# Basis-Image
FROM openjdk:21-jdk-slim

# Arbeitsverzeichnis
WORKDIR /app

COPY . /app

# Stelle sicher, dass Gradle ausgeführt werden kann
RUN chmod +x ./gradlew

# Baue das Projekt mit Gradle
RUN ./gradlew build

# Kopiere die erzeugte JAR-Datei ins Containerverzeichnis
RUN cp build/libs/netchat-1.0-SNAPSHOT-all.jar /app/netchat.jar

# Anwendung starten
CMD ["java", "-jar", "/app/netchat.jar"]
