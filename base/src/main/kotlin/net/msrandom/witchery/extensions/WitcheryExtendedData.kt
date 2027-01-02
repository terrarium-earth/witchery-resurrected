@file:Suppress("UNCHECKED_CAST")
@file:JvmName("WitcheryExtendedData")

package net.msrandom.witchery.extensions

import com.mojang.serialization.Codec
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.network.SyncSelfExtendedDataPacket
import net.neoforged.neoforge.attachment.AttachmentSyncHandler
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.attachment.IAttachmentHolder
import net.neoforged.neoforge.attachment.IAttachmentSerializer
import net.neoforged.neoforge.registries.DeferredHolder
import java.util.*

internal val clientMedallionUpdatable = hashMapOf<ResourceKey<AttachmentType<*>>, StreamCodec<in RegistryFriendlyByteBuf, *>>()
internal val clientDictated = hashSetOf<ResourceKey<AttachmentType<*>>>()
internal val updateHandlers = hashMapOf<ResourceKey<AttachmentType<*>>, (entity: Entity, value: Any?) -> Unit>()

@Deprecated("")
operator fun <E : Entity, T : Any> DeferredHolder<AttachmentType<*>, AttachmentType<T>>.get(entity: E): T = entity.getData(this)

operator fun <E : Entity, T : Any> DeferredHolder<AttachmentType<*>, AttachmentType<T>>.set(entity: E, value: T?) {
    updateHandlers[key]?.invoke(entity, value)
}

private fun <E : Entity, T : Any> handleCallbacks(
    holder: DeferredHolder<AttachmentType<*>, AttachmentType<T>>,
    defaultValue: T,
    streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>?,
    dictatedByClient: Boolean,
    onSet: ((entity: E, oldValue: T, newValue: T) -> Unit)?,
) {
    val key = holder.key!!

    if (streamCodec != null) {
        clientMedallionUpdatable[key] = streamCodec
    }

    if (dictatedByClient) {
        clientDictated.add(key)
    }

    updateHandlers[key] = { entity, value ->
        entity as E
        value as T?

        val oldValue = holder[entity]

        if (value == null || value == defaultValue) {
            entity.removeData(holder)

            onSet?.invoke(entity, oldValue, defaultValue)
        } else {
            entity.setData(holder, value)

            onSet?.invoke(entity, oldValue, value)
        }

        if (key in clientMedallionUpdatable && entity.level().isClientSide) {
            sendToServer(SyncSelfExtendedDataPacket.from(holder, value ?: defaultValue))
        }
    }
}

@Suppress("UNCHECKED_CAST")
fun <T : Any> streamCodec(attachmentType: AttachmentType<T>, key: ResourceKey<AttachmentType<*>>): StreamCodec<in RegistryFriendlyByteBuf, T>? =
    clientMedallionUpdatable[key] as? StreamCodec<in RegistryFriendlyByteBuf, T>

fun <E : Entity, T : Any> optionalAttachment(
    name: String,
    registrar: ContentRegistrar<AttachmentType<*>>,
    codec: Codec<T>? = null,
    networkCodec: StreamCodec<in RegistryFriendlyByteBuf, T>? = null,
    copyOnDeath: Boolean = true,
    dictatedByClient: Boolean = false,
    onSet: ((entity: E, oldValue: Optional<T>, newValue: Optional<T>) -> Unit)? = null,
) = ExtendedDataType(
    name,
    registrar,
    Optional.empty(),
    codec?.xmap(Optional<T>::of, Optional<T>::get),
    (networkCodec as? StreamCodec<RegistryFriendlyByteBuf, T>)?.apply(ByteBufCodecs::optional),
    copyOnDeath,
    dictatedByClient,
    onSet,
)

@Suppress("FunctionName")
fun <E : Entity, T : Any> ExtendedDataType(
    name: String,
    registrar: ContentRegistrar<AttachmentType<*>>,
    defaultValue: T,
    codec: Codec<T>? = null,
    networkCodec: StreamCodec<in RegistryFriendlyByteBuf, T>? = null,
    copyOnDeath: Boolean = true,
    dictatedByClient: Boolean = false,
    onSet: ((entity: E, oldValue: T, newValue: T) -> Unit)? = null,
): DeferredHolder<AttachmentType<*>, AttachmentType<T>> {
    val holder = registrar.register(name) {
        AttachmentType
            .builder { -> defaultValue }
            .apply {
                if (codec != null) {
                    serialize(object : IAttachmentSerializer<Tag, T> {
                        override fun read(
                            holder: IAttachmentHolder,
                            tag: Tag,
                            provider: HolderLookup.Provider,
                        ): T {
                            val value = codec.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag).orThrow

                            onSet?.invoke(holder as E, defaultValue, value)

                            return value
                        }

                        override fun write(
                            value: T,
                            provider: HolderLookup.Provider,
                        ) = if (value == defaultValue) {
                            null
                        } else {
                            codec.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), value).orThrow
                        }
                    })

                    if (copyOnDeath) {
                        copyOnDeath()

                        copyHandler { value, holder, _ ->
                            onSet?.invoke(holder as E, defaultValue, value)

                            value
                        }
                    }
                }

                if (networkCodec != null && !dictatedByClient) {
                    sync(object : AttachmentSyncHandler<T> {
                        override fun write(
                            registryFriendlyByteBuf: RegistryFriendlyByteBuf,
                            value: T,
                            initial: Boolean,
                        ) {
                            networkCodec.encode(registryFriendlyByteBuf, value)
                        }

                        override fun read(
                            entity: IAttachmentHolder,
                            registryFriendlyByteBuf: RegistryFriendlyByteBuf,
                            oldValue: T?,
                        ): T {
                            val newValue = networkCodec.decode(registryFriendlyByteBuf)

                            onSet?.invoke(entity as E, oldValue ?: defaultValue, newValue)

                            return newValue
                        }
                    })
                }
            }
            .build()
    }

    handleCallbacks(holder, defaultValue, networkCodec, dictatedByClient, onSet)

    return holder
}
