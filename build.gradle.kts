plugins {
    id("java")
}

group = "main"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation("org.json:json:20231013") // Aktualisierte JSON-Bibliothek
    implementation("io.socket:socket.io-client:2.1.1") // Aktualisierte Socket.IO-Client Version
    implementation("io.socket:socket.io-server:4.1.2") // Verwende ebenfalls eine passende Version für den Server
    implementation("io.socket:engine.io-server:6.3.2") // Verwende ebenfalls eine passende Version für den Server
    implementation("jakarta.servlet:jakarta.servlet-api:5.0.0")

}

tasks.test {
    useJUnitPlatform()
}
