plugins {
    id("java-library")
    id("maven-publish")
}

group = "edu.io"

val buildNumber = "git rev-list --count HEAD".runCommand().trim()
version = "1.0.$buildNumber"

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    compileOnly("org.jetbrains:annotations:24.1.0")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

//---
fun String.runCommand(): String {
    return ProcessBuilder(*this.split("\\s".toRegex()).toTypedArray())
        .redirectErrorStream(true)
        .start()
        .inputStream.bufferedReader()
        .readText()
}