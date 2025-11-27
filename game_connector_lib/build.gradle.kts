plugins {
    id("java-library")
    id("maven-publish")
}

group = "edu.io.net"

repositories {
    mavenCentral()
}

java {
    withSourcesJar()
}

dependencies {
    compileOnly("org.jetbrains:annotations:24.1.0")

    implementation(project(":game_common"))

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
