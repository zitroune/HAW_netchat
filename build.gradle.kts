plugins {
    id("java")
    id("org.springframework.boot") version "3.1.4" // Aktuelle Spring Boot-Version
    id("io.spring.dependency-management") version "1.1.3" // Für Dependency Management
}

group = "main"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation ("org.projectlombok:lombok")
    annotationProcessor ("org.projectlombok:lombok")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation("org.json:json:20231013") // Aktualisierte JSON-Bibliothek
    implementation ("org.jline:jline:3.21.0")
}

tasks.test {
    useJUnitPlatform()
}
