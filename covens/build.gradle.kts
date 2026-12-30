cloche {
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
