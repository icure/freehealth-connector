import org.gradle.kotlin.dsl.flatDir
import java.util.*

pluginManagement {
    repositories {
        mavenLocal()
        google()
        gradlePluginPortal()
        mavenCentral()
        maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure") }
        maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure-public") }
        maven { url = uri("https://www.e-contract.be/maven2") }
        maven { url = uri("https://plugins.gradle.org/m2/") }
        maven { url = uri("https://repo.spring.io/plugins-release") }
        maven { url = uri("https://jitpack.io") }
        flatDir {
            dirs("libs")
        }

    }
}

rootProject.name = "freehealth-connector"

dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    @Suppress("UnstableApiUsage")
    repositories {
        google()
        mavenLocal()
        mavenCentral()
        maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure") }
        maven { url = uri("https://europe-west1-maven.pkg.dev/taktik-icure/maven-icure-public") }
        maven { url = uri("https://www.e-contract.be/maven2") }
        maven {
            url = uri("https://repo.spring.io/milestone")
            content { includeGroup("org.springframework.cloud") }
        }
        maven { url = uri("https://repo.ehealth.fgov.be/artifactory/maven2") }
        maven { url = uri("https://jitpack.io") }
    }

    versionCatalogs {
        create("libs") {
            from(files("./libs.versions.toml"))
        }
    }
}
