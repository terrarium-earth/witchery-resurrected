package net.msrandom.kotlinutils.registry

import com.mojang.serialization.Codec
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DataPackRegistryEvent
import net.neoforged.neoforge.registries.NewRegistryEvent
import net.neoforged.neoforge.registries.RegistryBuilder

class RegistryRegistrar {
    private val registries = mutableListOf<Registry<*>>()
    private val codecRegistries = mutableListOf<CodecRegistryInfo<*>>()

    fun <T : Any> builtIn(id: ResourceLocation): Registry<T> {
        val registry = RegistryBuilder<T>(ResourceKey.createRegistryKey(id)).sync(true).create()

        registries.add(registry)

        return registry
    }

    fun <T : Any> syncedData(
        id: ResourceLocation,
        codec: Codec<T>,
        networkCodec: Codec<T>,
        callback: (RegistryBuilder<T>) -> Unit = {},
    ) = syncedData(
        id,
        { codec },
        { networkCodec },
        callback,
    )

    fun <T : Any> data(
        id: ResourceLocation,
        codec: Codec<T>,
        callback: (RegistryBuilder<T>) -> Unit = {},
    ) = data(
        id,
        { codec },
        callback,
    )

    fun <T : Any> syncedData(
        id: ResourceLocation,
        codec: () -> Codec<T>,
        networkCodec: () -> Codec<T>,
        callback: RegistryBuilder<T>.() -> Unit = {},
    ): ResourceKey<Registry<T>> {
        val key = ResourceKey.createRegistryKey<T>(id)

        codecRegistries.add(CodecRegistryInfo(key, codec, networkCodec, callback))

        return key
    }

    fun <T : Any> data(
        id: ResourceLocation,
        codec: () -> Codec<T>,
        callback: RegistryBuilder<T>.() -> Unit = {},
    ): ResourceKey<Registry<T>> {
        val key = ResourceKey.createRegistryKey<T>(id)

        codecRegistries.add(CodecRegistryInfo(key, codec, null, callback))

        return key
    }

    fun initialize(bus: IEventBus) {
        bus.addListener(NewRegistryEvent::class.java) {
            for (registry in registries) {
                it.register(registry)
            }
        }

        bus.addListener(DataPackRegistryEvent.NewRegistry::class.java) {
            fun <T : Any> addRegistry(info: CodecRegistryInfo<T>) =
                it.dataPackRegistry(info.key, info.codec(), info.networkCodec?.invoke(), info.callback)

            for (info in codecRegistries) {
                addRegistry(info)
            }
        }
    }
}

fun <T : Any> Registry<T>.getIdByKey(key: ResourceLocation) = getId(get(key))

fun <T : Any> Registry<T>.getNonDefaultedKey(value: T) = getKeyOrNull(value)!!

internal data class CodecRegistryInfo<T : Any>(
    val key: ResourceKey<Registry<T>>,
    val codec: () -> Codec<T>,
    val networkCodec: (() -> Codec<T>)?,
    val callback: (RegistryBuilder<T>) -> Unit,
)
