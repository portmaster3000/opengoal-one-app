// Jak and Daxter Collection Edition: OpenGOAL's engine (source 0.3.9, our Android build in D:\jak-android) as an Android app for his phone only. Never shared.
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "OasisJak"
include(":app")
