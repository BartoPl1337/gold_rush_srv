plugins {
    id("java")
}

group = "edu.io.net"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":game_common"))

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}