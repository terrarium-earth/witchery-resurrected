package net.msrandom.witchery.config

import net.msrandom.kotlinutils.config.ConfigFormatHandler
import net.msrandom.kotlinutils.config.ConfigModule
import java.util.concurrent.ConcurrentHashMap

object ConfigManager {
    private val MODULES = ConcurrentHashMap<String, ConfigModule>()

    @JvmStatic
    operator fun get(module: String) = ModuleBuilder(module, ConfigModule.JSON)

    fun update() {
        MODULES.values.forEach(ConfigModule::update)
    }

    class ModuleBuilder(private val path: List<String>, private val format: ConfigFormatHandler<*>) {
        constructor(module: String, format: ConfigFormatHandler<*>) : this(listOf(module), format)

        operator fun get(module: String) =
            ModuleBuilder(path + module, format)

        operator fun invoke() = MODULES.computeIfAbsent(path.joinToString("/")) { ConfigModule(it, format) }
    }
}
