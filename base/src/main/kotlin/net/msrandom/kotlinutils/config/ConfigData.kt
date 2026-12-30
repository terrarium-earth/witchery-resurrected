package net.msrandom.kotlinutils.config

import net.neoforged.fml.loading.FMLPaths
import java.nio.file.Path

val CONFIG_PATH: Path = FMLPaths.CONFIGDIR.get()

enum class ConfigSide {
    CLIENT,
    SERVER
}
