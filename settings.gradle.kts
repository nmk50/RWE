pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    // JDK 25 is required by the project; let Gradle provision it when the host JDK differs.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "RWX"

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://artifacts.consensys.net/public/maven/maven/")
        maven("https://jitpack.io")
        gradlePluginPortal()
    }
}

include(":core")
include(":ui")
include(":mod-api")
include(":mod-tools")
include(":slick2d-lwjgl3")
include(":desktop")
include(":android")
