
plugins {
    id("java")
    //id("io.freefair.lombok") version "8.3"
    id("org.springframework.boot") version "3.1.4"
    id("io.spring.dependency-management") version "1.1.0"
    application
    id("com.github.johnrengelman.shadow") version "8.1.1" // Version anpassen
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    //implementation("org.springframework.boot:spring-boot-starter-data-rest")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    //("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
    runtimeOnly("com.h2database:h2")
    //implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("com.fasterxml.jackson.core:jackson-databind") // Für JSON-Serialisierung
    implementation("org.jline:jline:3.21.0")
    implementation("io.projectreactor:reactor-core:3.5.8")
    testImplementation("org.mockito:mockito-core:4.8.0")
    testImplementation ("org.junit.jupiter:junit-jupiter:5.10.0")
}

application {
    // Hauptklasse deiner Anwendung
    mainClass.set("main.Main")
}

// Konfiguration für das Shadow-JAR
tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    manifest {
        attributes(
                "Main-Class" to "com.example.Main"
        )
    }
}

tasks.test {
    useJUnitPlatform()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}