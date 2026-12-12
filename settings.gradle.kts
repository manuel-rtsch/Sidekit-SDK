pluginManagement {
    includeBuild("build-logic")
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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Local staging repository used to verify a publish before it is pushed. It is empty
        // during normal development.
        maven {
            name = "sidekitLocal"
            url = uri(rootDir.resolve("build/local-repo"))
        }
        // The exact tree the publish workflow deploys to GitHub Pages, so a published release can
        // be resolved locally before it ships. Consumers use the https:// URL instead.
        maven {
            name = "sidekitPages"
            url = uri(rootDir.resolve("build/pages-repo"))
        }
    }
}

rootProject.name = "Sidekit-SDK"
include(":sidekit")
include(":sidekit-sdk")
include(":sidekit-conventions")