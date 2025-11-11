import java.io.ByteArrayOutputStream

plugins {
    base
}

val versionMajor: String by project
val versionMinor: String by project
val versionBuild = gitCommitCount()

version = "$versionMajor.$versionMinor.$versionBuild"

allprojects {
    group = "edu.io.net"
    version = rootProject.version

    tasks.withType<Jar> {
        manifest {
            attributes(
                "Implementation-Title" to project.name,
                "Implementation-Version" to project.version
            )
        }
    }
}

println("Building version: $version")

fun gitCommitCount(): Int {
    val stdout = ByteArrayOutputStream()
    exec {
        commandLine("git", "rev-list", "--count", "v$versionMajor.0..HEAD")
        standardOutput = stdout
        isIgnoreExitValue = true
    }
    return stdout.toString().trim().toIntOrNull() ?: 0
}
