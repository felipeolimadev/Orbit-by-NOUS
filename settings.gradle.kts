pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.namespace == "androidx") {
                useModule("androidx.compose:compose-bom:2024.10.00")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://maven.pkg.github.com/felipeolimadev/Design-System-NOUS")
            content { includeGroup("com.felipeserver.nous") }
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
            }
        }
    }
}

if (file("../Design-System-NOUS").isDirectory && providers.gradleProperty("nousLocal").orNull == "true") {
    includeBuild("../Design-System-NOUS") {
        dependencySubstitution {
            substitute(module("com.felipeserver.nous:designsystem")).using(project(":designsystem"))
        }
    }
}

rootProject.name = "NOUS-Orbit"
include(":app")
