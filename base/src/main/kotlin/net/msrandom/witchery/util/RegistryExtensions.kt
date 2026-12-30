package net.msrandom.witchery.util

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import kotlin.jvm.optionals.getOrNull

/**
 * Uses one of:
 * The server or client registry from the registry access (for data registries), if possible
 * The built-in registry, applicable to things like minecraft:item
 *
 * @param key The registry key
 * @return The actual registry
 */
@Deprecated("Nothing but trouble. Use locally available registry accesses.")
fun <T> registry(key: ResourceKey<out Registry<T>>): Registry<T> {
    val location = key.location()

    val dynamicRegistry: Registry<*>? = globalRegistryAccess?.registry(key)?.getOrNull()
    val defaultRegistry: Registry<*>? = BuiltInRegistries.REGISTRY.get(location)

    val registry = listOfNotNull(dynamicRegistry, defaultRegistry).firstOrNull()

    @Suppress("UNCHECKED_CAST")
    return registry as? Registry<T> ?: throw IllegalArgumentException("Unknown registry ${key.location()}")
}
