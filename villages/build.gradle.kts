cloche {
    metadata {
        name = "Witchery: Resurrected - Villages"

        description = """
            Everything a Village needs to fortify and defend themselves from the Horrors of the Night.
            Just watch out for looting Witches.
        """
    }
    singleTarget {
        neoforge {
            mixins.from("src/main/witchery-villages.mixins.json")
        }
        neoforge {
            dependencies {
                modLocalImplementation(projects.dreams)
                modLocalImplementation(projects.mutations)
            }
        }
    }
}
