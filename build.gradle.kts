plugins {
    id("java")
    id("org.springframework.boot") version "3.1.4"
    id("io.spring.dependency-management") version "1.1.0"
    application
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.projectlombok:lombok:1.18.30")
    implementation("org.jline:jline-terminal-jansi:3.21.0")
    implementation("org.fusesource.jansi:jansi:2.4.0")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
    runtimeOnly("com.h2database:h2")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("org.jline:jline:3.26.0")
    implementation("io.projectreactor:reactor-core:3.5.8")
    testImplementation("org.mockito:mockito-core:4.8.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
}

application {
    mainClass.set("main.Main") // Deine Hauptklasse angeben
}

tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    archiveBaseName.set("netchat") // Basisname des JARs
    archiveClassifier.set("all") // Kennzeichnung des Fat-JARs
    archiveVersion.set("1.0-SNAPSHOT") // Version übernehmen
    manifest {
        attributes(
            "Main-Class" to "main.Main" // Muss zu deiner Hauptklasse passen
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
