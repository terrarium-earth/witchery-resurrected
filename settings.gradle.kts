import earth.terrarium.cloche.cloche

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "witchery-resurrected"

pluginManagement {
    repositories {
        gradlePluginPortal()

        maven(url = "https://maven.msrandom.net/repository/cloche/")
    }
}

plugins {
    kotlin("jvm") version "2.2.20" apply false
    id("com.google.devtools.ksp") version "2.2.0-2.0.2" apply false
    id("earth.terrarium.cloche") version "0.19.15"
}

/*gradle.settingsEvaluated {
    buildCache {
        remote<HttpBuildCache> {
            url = uri("http://142.93.7.21:13355/")
            isAllowInsecureProtocol = true

            credentials {
                username = System.getenv("TERRARIUM_BUILD_CACHE_USERNAME")
                password = System.getenv("TERRARIUM_BUILD_CACHE_PASSWORD")
            }
        }
    }
}*/

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS

    repositories {
        cloche.librariesMinecraft()

        mavenCentral()

        cloche {
            mavenNeoforgedMeta()
            mavenParchment()

            mavenNeoforged()
            main()
        }

        maven(url = "https://maven.blamejared.com/")
        maven(url = "https://maven.theillusivec4.top/")

        maven(url = "https://www.cursemaven.com/") {
            content {
                includeGroup("curse.maven")
            }
        }

        maven(url = "https://maven.ladysnake.org/releases/")

        maven(url = "https://ytg1234.github.io/maven/")
        maven(url = "https://dvs1.progwml6.com/files/maven/")

        maven(url = "https://thedarkcolour.github.io/KotlinForForge/")
    }
}

fun includePublic(vararg names: String) {
    include(*names)
}

fun includePrivate(vararg names: String) {
    for (name in names) {
        val file = file("../private/$name")

        if (file.exists()) {
            include(name)
            project(":$name").projectDir = file
        }
    }
}

includePublic(
    "base",
    "infusions",
    "symbology",
    "mutations",
    "covens",
    "dreams",
    "brewing",
    "werewolves",
    "vampires",
    "villages",
)

includePrivate(
    "foresight",
    "necromancy",
    "hunters",
    "torment",
    "goblins",
    "mirrors",
)

include("base:enum-extension-processor")
