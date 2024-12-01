plugins {
    id("java")
    id("application")
    id("com.github.johnrengelman.shadow") version "8.1.1" // Shadow-Plugin
}

group = "main"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
    implementation("org.jline:jline:3.21.0") // JLine für das Terminal
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

application {
    mainClass.set("main.Main") // Hauptklasse der Anwendung
    applicationDefaultJvmArgs = listOf("-Dfile.encoding=UTF-8")
}

tasks.jar {
    manifest {
        attributes(
            "Main-Class" to "main.Main" // Vollqualifizierter Name der Main-Klasse
        )
    }
}

tasks {
    shadowJar {
        archiveClassifier.set("") // Entfernt "-all" aus dem Namen der JAR-Datei
        mergeServiceFiles() // Fügt alle service-Definitionen zusammen
    }
}

tasks.test {
    useJUnitPlatform()
}
