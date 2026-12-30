cloche {
    metadata {
        name = "Witchery: Resurrected - Covens"

        description = """
            Everything a Witch needs to form, call, and participate in a Coven of their peers.
            Try not to upset them.
        """
    }
    singleTarget {
        neoforge {
            mixins.from("src/main/witchery-covens.mixins.json")

            dependencies {
                // TODO Remove from here
                modImplementation(projects.symbology)
            }

            data {
                dependencies {
                    modImplementation(projects.symbology)
                    modLocalImplementation(projects.dreams)
                }
            }
        }
    }
}
