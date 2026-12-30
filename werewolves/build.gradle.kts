cloche {
    metadata {
        name = "Witchery: Resurrected - Werewolves"

        description = """
            Everything a Witch needs to unleash their inner Beast, becoming a Wolf or hybrid Wolfman to howl at a Full Moon.
            Call 1-800-Not-A-Real-Number.com today for your chance to participate in the Wild Hunt
        """
    }
    singleTarget {
        neoforge {
            mixins.from("src/main/witchery-werewolves.mixins.json")
            mixins.from("src/main/witchery-werewolves-client.mixins.json")

            dependencies {
                modCompileOnly(projects.brewing)
                // modCompileOnly(projects.hunters)
            }

            data {
                dependencies {
                    modLocalImplementation(projects.brewing)
                    modLocalImplementation(projects.vampires)
                }
            }
        }
    }
}
