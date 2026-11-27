pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "JarvisPro"

include(":app")
include(":core:common")
include(":core:data")
include(":core:design-system")
include(":feature:home")
include(":feature:chat")
include(":feature:models")
include(":feature:settings")
