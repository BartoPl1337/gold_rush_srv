plugins {
    id("java-library")
    id("maven-publish")
}

group = "edu.io"

val major = 1
val minor = 0
val buildNumber = "git rev-list --count HEAD".runCommand().trim()
version = "$major.$minor.$buildNumber"

repositories {
    mavenCentral()
}

java {
    withSourcesJar()
    withJavadocJar()
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.javadoc {
    isFailOnError = false
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        charSet = "UTF-8"
        links("https://docs.oracle.com/en/java/javase/17/docs/api/")
        addBooleanOption("html5", true)
    }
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