pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

// From: https://github.com/aldoKelvianto/ToysApp/blob/main/settings.gradle.kts
plugins {
    // alias(libs.plugins.build.health)
    id("com.autonomousapps.build-health") version "3.1.0"

    id("org.jetbrains.kotlin.jvm") version "2.2.20" apply false
    id("com.android.application") version "8.13.0" apply false
    id("org.jetbrains.kotlin.android") version "2.2.20" apply false
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "pddid"
include(":app")
