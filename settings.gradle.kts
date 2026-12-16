pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://jitpack.io")
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        exclusiveContent {
            forRepository {
                maven {
                    url = uri(providers.gradleProperty("fuyaoRepository").orNull
                        ?: rootDir.resolve("../FuyaoUI/build/repository"))
                }
            }
            filter { includeGroup("ing.fuyaoskyrocket.ui") }
        }

        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

rootProject.name = "FuyaoLocale"
include(":app")
include(":hidden_api")
