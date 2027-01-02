pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "regu"

include(":app")
include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":feature:tasks")
include(":benchmark")
include(":devicetest")
