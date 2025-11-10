import java.io.ByteArrayOutputStream

plugins {
    id("java-library")
    id("maven-publish")
}

group = "edu.io"

val versionMajor: String by project
val versionMinor: String by project

fun gitCommitCount(): Int {
    val stdout = ByteArrayOutputStream()
    exec {
        commandLine("git", "rev-list", "--count", "HEAD")
        standardOutput = stdout
        isIgnoreExitValue = true
    }
    return stdout.toString().trim().toIntOrNull() ?: 0
}

val versionBuild = gitCommitCount()
version = "$versionMajor.$versionMinor.$versionBuild"

val generatedDir = layout.buildDirectory.dir("generated/sources/version")

val generateVersionClass by tasks.registering {
    val outputDir = generatedDir.get().asFile
    outputs.dir(outputDir)
    doLast {
        val pkg = "edu.io.net"
        val file = file("${outputDir}/${pkg.replace('.', '/')}/Version.java")
        file.parentFile.mkdirs()
        file.writeText(
            """
            package $pkg;

            public final class Version {
                public static final int MAJOR = $versionMajor;
                public static final int MINOR = $versionMinor;
                public static final int BUILD = $versionBuild;
                public static final String FULL = "${project.version}";
            }
            """.trimIndent()
        )
    }
}

sourceSets {
    named("main") {
        java.srcDir(generatedDir)
    }
}

repositories {
    mavenCentral()
}

java {
    withSourcesJar()
    withJavadocJar()
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.named("compileJava") {
    dependsOn(generateVersionClass)
}
tasks.named("sourcesJar") {
    dependsOn(generateVersionClass)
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

////---
//fun String.runCommand(): String {
//    return ProcessBuilder(*this.split("\\s".toRegex()).toTypedArray())
//        .redirectErrorStream(true)
//        .start()
//        .inputStream.bufferedReader()
//        .readText()
//}