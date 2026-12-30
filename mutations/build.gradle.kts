cloche {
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
