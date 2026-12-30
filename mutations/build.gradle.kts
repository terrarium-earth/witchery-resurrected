cloche {
    metadata {
        name = "Witchery: Resurrected - Mutations"

        description = """
            Everything a Witch needs to mutate the flesh of Plants and Animals in a mockery of Evolution.
            After all, why shouldn't a monkey have wings?
        """
    }
    singleTarget {
        neoforge {
            mixins.from("src/main/witchery-mutations.mixins.json")
            mixins.from("src/main/witchery-mutations-client.mixins.json")

            dependencies {
                modCompileOnly(projects.brewing)
                // modImplementation(projects.dreams)
            }

            data {
                dependencies {
                    modLocalImplementation(projects.infusions)
                    modLocalImplementation(projects.brewing)
                }
            }
        }
    }
}
