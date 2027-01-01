import earth.terrarium.cloche.ClocheExtension
import earth.terrarium.cloche.api.metadata.CommonMetadata
import net.peanuuutz.tomlkt.buildTomlTable
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") apply false
    id("earth.terrarium.cloche")
    base
    idea
    `maven-publish`
}

val simpleEventHandler = dependencies.create("net.msrandom.events:SimpleEventHandler:1.0.0-1")

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    if (project.parent != rootProject) {
        return@subprojects
    }

    apply(plugin = "earth.terrarium.cloche")
    apply(plugin = "idea")
    apply(plugin = "maven-publish")

    val isBase = project.name == rootProject.projects.base.name
    val cloche = the<ClocheExtension>()

    base {
        archivesName.set("${rootProject.name}-$name")
    }

    java {
        toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    }

    cloche.minecraftVersion = "1.21.1"

    tasks.withType<JavaCompile> {
        options.compilerArgs.addAll(listOf("-Xmaxerrs", "2147483647", "-Xmaxwarns", "2147483647"))
    }

    cloche.metadata {
        modId = if (isBase) {
            "witchery"
        } else {
            "witchery_${project.name}"
        }

        if (!isBase) {
            require(modId = "witchery", version = "0", ordering = CommonMetadata.Dependency.Ordering.After)
        }

        license = "ARR"
    }

    cloche.singleTarget {
        neoforge {
            loaderVersion = "21.1.265"

            metadata {
                modLoader = "kotlinforforge"
                loaderVersion("5")
            }

            // TODO (cloche) Access wideners should be in consumable configurations
            accessWideners.from(
                rootProject.files(
                    "witchery.accessWidener",
                    "witchery-client.accessWidener",
                )
            )

            data {
                accessWideners.from(
                    rootProject.files(
                        "witchery-data.accessWidener",
                        "witchery-client-data.accessWidener",
                    )
                )

                legacyClasspath(simpleEventHandler)
            }

            dependencies {
                if (isBase) {
                    include(simpleEventHandler)
                } else {
                    modApi(rootProject.projects.base)
                }

                legacyClasspath(simpleEventHandler)
                compileOnly(simpleEventHandler)
            }

            runs {
                server()
                client()

                data {
                    if (!isBase) {
                        // TODO Do this automatically in Cloche
                        arguments("--existing-mod", "witchery")
                    }
                }
            }
        }
    }

    tasks.named("runData") {
        if (gradle.startParameter.taskNames.none { "runData" in it || "jar" in it.lowercase() || "build" in it || "assemble" in it }) {
            enabled = false
        }
    }

    cloche.mappings {
        official()
        parchment("2024.11.17")
    }

    tasks.withType<KotlinCompile> {
        incremental = true
        compilerOptions.jvmDefault = JvmDefaultMode.NO_COMPATIBILITY
    }
}

cloche {
    metadata {
        modId = "witchery_dev"
    }

    minecraftVersion = "1.21.1"

    singleTarget {
        neoforge {
            loaderVersion = "21.1.230"

            accessWideners.from(
                rootProject.files(
                    "witchery.accessWidener",
                    "witchery-client.accessWidener",
                    "brewing/witchery_brewing.accessWidener",
                    "vampires/witchery_vampires.accessWidener",
                )
            )

            mixins.from("src/main/witchery-dev.mixins.json", "src/main/witchery-dev-client.mixins.json")

            dependencies {
                val modules = listOf(
                    projects.base,
                    projects.brewing,
                    projects.covens,
                    projects.dreams,
                    projects.infusions,
                    projects.symbology,
                    projects.mutations,
                    projects.vampires,
                    projects.villages,
                    projects.werewolves,

                    /*projects.foresight,
                    projects.goblins,
                    projects.hunters,
                    projects.infusions,
                    projects.mirrors,
                    projects.necromancy,
                    projects.torment,
                    */
                )

                for (module in modules) {
                    include(module)
                    localImplementation(module)
                }

                localImplementation("net.neoforged:render-nurse:0.0.14")
                legacyClasspath("org.tinspin:tinspin-indexes:2.1.5")
                legacyClasspath("com.github.quickhull3d:quickhull3d:1.0.0")
                legacyClasspath(simpleEventHandler)
            }

            runs {
                server()

                client {
                    // jvmArgs("-XX:StartFlightRecording=settings=profile,filename=profiler.jfr")
                    property("mixin.debug.export", "true")
                    property("neoforge.rendernurse.renderdoc.library", "/usr/lib/librenderdoc.so")
                    env("LD_PRELOAD", "/usr/lib/librenderdoc.so")
                }
            }
        }
    }
}

idea {
    module {
        // isDownloadSources = true
    }
}

tasks.jar {
    include("META-INF/*")
    exclude("META-INF/neoforge.mods.toml")

    manifest {
        attributes(
            "FMLModType" to "GAMELIBRARY"
        )
    }
}
