cloche {
    singleTarget {
        neoforge {
            mixins.from(
                "src/main/witchery-brewing.mixins.json",
                "src/main/witchery-brewing-client.mixins.json",
            )

            accessWideners.from(files("witchery_brewing.accessWidener"))

            dependencies {
                val quickhull = module("com.github.quickhull3d:quickhull3d:1.0.0")
                compileOnly(quickhull)
                legacyClasspath(quickhull)
                include(quickhull)
                // modCompileOnly(module(group = "mcjty.theoneprobe", name = "TheOneProbe-1.12", version = "1.12-1.4.28-17"))
                // modCompileOnly(module(group = "curse.maven", name = "hwyla-253449", version = "2568751"))
            }
        }
    }
}
