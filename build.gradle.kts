plugins {
    id("java")
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "com.antdemo"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

javafx {
    version = "21"
    modules = listOf("javafx.controls", "javafx.graphics", "javafx.fxml")
    configuration = "implementation"
}

dependencies {
    // JUnit 5
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Picocli for CLI
    implementation("info.picocli:picocli:4.7.5")
    annotationProcessor("info.picocli:picocli-codegen:4.7.5")

    // SLF4J (simple)
    implementation("org.slf4j:slf4j-api:2.0.9")
    implementation("org.slf4j:slf4j-simple:2.0.9")
}

application {
    // Permettre de spécifier une autre classe main via -PmainClass=...
    mainClass.set(project.findProperty("mainClass") as String? ?: "com.antdemo.view.App")
}

tasks.test {
    useJUnitPlatform()
}

// Tâche CLI
tasks.register<JavaExec>("runCli") {
    group = "application"
    description = "Run CLI mode"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.antdemo.controller.CliController")
    standardInput = System.`in`

    if (project.hasProperty("cliArgs")) {
        args = (project.property("cliArgs") as String).split("\\s+".toRegex())
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

