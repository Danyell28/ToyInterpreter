plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

javafx {
    version = "25"
    modules = listOf("javafx.controls", "javafx.fxml")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
application {
    mainClass = "interpreter.view.gui.GuiMain"
}

tasks.register<JavaExec>("runText") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "interpreter.Main"
    standardInput = System.`in`
    workingDir = rootDir
}
tasks.named<JavaExec>("run") {
    standardInput = System.`in` // keyboard input for the text menu
}
tasks.named<Test>("test") {
    useJUnitPlatform()
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
    workingDir = rootDir // new: test.in and log files in the project root
}
