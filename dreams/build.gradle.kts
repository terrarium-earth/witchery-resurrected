import net.peanuuutz.tomlkt.TomlArray
import net.peanuuutz.tomlkt.TomlLiteral
import net.peanuuutz.tomlkt.asTomlArray
import net.peanuuutz.tomlkt.asTomlTable
import net.peanuuutz.tomlkt.buildTomlTable

plugins {
    id("com.google.devtools.ksp")
}

cloche {
    metadata {
        name = "Witchery: Resurrected - Dreams"

        description = """
            Everything a Witch needs to wander into the Land of Dreams, avoid Nightmares, and perform Astral Projection. 
            Oh, and grow bark from their flesh.
        """
    }
    singleTarget {
        neoforge {
            metadata {
                withToml {
                    withElement {
                        buildTomlTable {
                            for ((key, value) in entries) {
                                if (key != "mods") {
                                    element(key, value)
                                    continue
                                }

                                val mod = value.asTomlArray()[0].asTomlTable()

                                val modifiedMod = buildTomlTable {
                                    for ((key, value) in mod) {
                                        element(key, value)
                                    }

                                    element("enumExtensions", TomlLiteral("META-INF/enumextensions.json"))
                                }

                                element(key, TomlArray(modifiedMod))
                            }
                        }
                    }
                }
            }

            mixins.from(
                "src/main/witchery-dreams.mixins.json",
                "src/main/witchery-dreams-client.mixins.json",
            )

            legacyClasspath("org.tinspin:tinspin-indexes:2.1.5")

            dependencies {
                val curiosVersion = "9.5.1+1.21.1"

                modCompileOnly(projects.infusions)
                modCompileOnly(projects.mutations)

                // TODO Remove this and move relevant code (book stuff) to base
                modImplementation(projects.brewing)

                modCompileOnly("top.theillusivec4.curios:curios-neoforge:$curiosVersion:api")
                modRuntimeOnly("top.theillusivec4.curios:curios-neoforge:$curiosVersion")

                localImplementation("org.tinspin:tinspin-indexes:2.1.5")
                include("org.tinspin:tinspin-indexes:2.1.5")
            }

            data {
                dependencies {
                    modImplementation(projects.infusions)
                    modImplementation(projects.mutations)
                }
            }
        }
    }
}

dependencies {
    ksp(projects.base.enumExtensionProcessor)
}
