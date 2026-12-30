cloche {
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
