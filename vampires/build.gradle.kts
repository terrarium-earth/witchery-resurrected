cloche {
    metadata {
        name = "Witchery: Resurrected - Vampires"

        description = """
            Everything a Witch needs to taint their blood with Lilith's Curse, becoming an undying, bloodthirsty Gentlewitch.
            Just watch out for the sun.
        """
    }
    singleTarget {
        neoforge {
            accessWideners.from(files("witchery_vampires.accessWidener"))
            mixins.from("src/main/witchery-vampires.mixins.json")

            dependencies {
                modCompileOnly(projects.brewing)
                modCompileOnly(projects.villages)
                // modCompileOnly(projects.hunters)

                modCompileOnly(module(group = "curse.maven", name = "blood-magic-224791", version = "2822288"))
                modCompileOnly(module(group = "curse.maven", name = "thaumcraft-223628", version = "2629023"))
            }

            data {
                dependencies {
                    localImplementation(projects.dreams)
                }
            }
        }
    }
}

configurations {
    create("example") {
        outgoing {
            capability("group:some-random-capability:1.0.0")
        }
    }
}
