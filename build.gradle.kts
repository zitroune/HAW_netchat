plugins {
    id("java")
    id("application")
    id("com.github.johnrengelman.shadow") version "8.1.1" // Shadow-Plugin
    id ("org.graalvm.buildtools.native") version "0.10.3"
}

group = "main"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.java-websocket:Java-WebSocket:1.5.3")
    implementation("ch.qos.logback:logback-classic:1.4.11")
    implementation("org.projectlombok:lombok:1.18.30")
    implementation ("net.java.dev.jna:jna:5.15.0")
    implementation ("net.java.dev.jna:jna-platform:5.15.0")
    implementation("com.googlecode.lanterna:lanterna:3.1.1")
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

tasks.named("distZip") {
    dependsOn(tasks.named("shadowJar"))
}

tasks.named("distTar") {
    dependsOn(tasks.named("shadowJar"))
}

tasks.named("startScripts") {
    dependsOn(tasks.named("shadowJar"))
}

tasks.named<Jar>("jar") {
    enabled = false // Standard-JAR deaktivieren
}

artifacts {
    add("archives", tasks.named("shadowJar").get())
}

tasks.test {
    useJUnitPlatform()
}
