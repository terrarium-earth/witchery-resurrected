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
        modId = "witchery"
        name = "Witchery: Resurrected"

        description = """
            Bringing witchcraft and nature magic to Minecraft: cauldrons, broomsticks, ritual circles, magical brews, a bit of necromancy and voodoo for good measure; all topped off with a fetching pointy hat. Oh, and watch out for the demons...
            A faithful remake by Terrarium with the goal of customizability and modernization without compromising the original vision & the powerful magics one is able to achieve.
        """

        require(modId = "kotlinforforge", version = "5")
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
                                    element("featureFlags", TomlLiteral("META-INF/featureflags.json"))
                                }

                                element(key, TomlArray(modifiedMod))
                            }
                        }
                    }
                }
            }

            mixins.from("src/main/kotlinutils.mixins.json")
            mixins.from("src/main/witchery.mixins.json")
            mixins.from("src/main/witchery-client.mixins.json")

            data {
                dependencies {
                    // modImplementation(group = "com.github.glitchfiend.biomesoplenty", name = "BiomesOPlenty", version = "1.12.2-7.0.1.2441", classifier = "universal")
                    // modImplementation(group = "net.sengir.forestry", name = "forestry_1.12.2", version = "5.8.2.422")
                }
            }

            dependencies {
                val kff = module("thedarkcolour:kotlinforforge-neoforge:5.10.0")

                compileOnlyApi(module(dependencies.kotlin("stdlib", "2.2.20").toString()))
                compileOnlyApi(module(dependencies.kotlin("reflect", "2.2.20").toString()))

                modApi(kff)

                modApi("mezz.jei:jei-1.21.1-neoforge:19.25.1.332")
                modCompileOnly(module(group = "curse.maven", name = "the-one-probe-245211", version = "6106998"))
                modCompileOnly(module(group = "vazkii.botania", name = "Botania", version = "1.16.5-420.3"))
                modCompileOnly(module(group = "curse.maven", name = "blood-magic-224791", version = "3870899"))
                // modCompileOnly(module(group = "curse.maven", name = "hwyla-253449", version = "2568751"))
                modCompileOnly(
                    module(
                        group = "top.theillusivec4.curios",
                        name = "curios-forge",
                        version = "1.16.5-4.1.0.0"
                    )
                )
                // modCompileOnly(module(group = "curse.maven", name = "wearable-backpacks-257572", version = "2800372"))
                modCompileOnly(module(group = "curse.maven", name = "morph-229080", version = "4397367"))

                /*
                modCompileOnly(group = "curse.maven", name = "thaumcraft-223628", version = "2629023")
                modCompileOnly(group = "curse.maven", name = "the-twilight-forest-227639", version = "3051450")
                */
            }
        }
    }
}

dependencies {
    ksp(projects.base.enumExtensionProcessor)
}
