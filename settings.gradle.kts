pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()

        // (optional here, not required)
        maven { url = uri("https://jitpack.io") }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        google()
        mavenCentral()

        // ✅ THIS IS THE IMPORTANT ONE
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "ExpenseTrackerPerfect"
include(":app", ":domain", ":data")