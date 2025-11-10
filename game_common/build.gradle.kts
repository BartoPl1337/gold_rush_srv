import java.io.ByteArrayOutputStream

plugins {
    java
}

fun gitCommitCount(): Int {
    val stdout = ByteArrayOutputStream()
    project.exec {
        commandLine("git", "rev-list", "--count", "HEAD")
        standardOutput = stdout
        isIgnoreExitValue = true
    }
    return stdout.toString().trim().toIntOrNull() ?: 0
}

val versionMajor: String = rootProject.extra["versionMajor"] as String
val versionMinor: String = rootProject.extra["versionMinor"] as String
val versionBuild = gitCommitCount()

version = "$versionMajor.$versionMinor.$versionBuild"

val generatedDir = layout.buildDirectory.dir("generated/sources/version")

val generateVersionClass by tasks.registering {
    val outputDir = generatedDir.get().asFile
    outputs.dir(outputDir)

    inputs.property("versionMajor", versionMajor)
    inputs.property("versionMinor", versionMinor)
    inputs.property("versionBuild") { versionBuild }

    doLast {
        val pkg = "edu.io.net"
        val file = file("${outputDir}/${pkg.replace('.', '/')}/Version.java")
        file.parentFile.mkdirs()
        file.writeText("""
            package $pkg;

            /**
             * Auto-generated version class
             */
            public final class Version {
                public static final int MAJOR = $versionMajor;
                public static final int MINOR = $versionMinor;
                public static final int BUILD = $versionBuild;
                public static final String FULL = "$version";
            }
        """.trimIndent())
    }
}

sourceSets {
    named("main") {
        java.srcDir(generatedDir)
    }
}

tasks.named("compileJava") {
    dependsOn(generateVersionClass)
}

repositories {
    mavenCentral()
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
