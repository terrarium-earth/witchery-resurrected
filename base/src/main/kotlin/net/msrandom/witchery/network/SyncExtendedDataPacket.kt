package net.msrandom.witchery.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.extensions.clientDictated
import net.msrandom.witchery.extensions.clientMedallionUpdatable
import net.msrandom.witchery.extensions.streamCodec
import net.msrandom.witchery.extensions.updateHandlers
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.neoforged.neoforge.attachment.AttachmentSync
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.NeoForgeRegistries

class SyncSelfExtendedDataPacket<T: Any> private constructor(
    private val attachmentType: AttachmentType<T>,
    private val attachmentTypeKey: ResourceKey<AttachmentType<*>>,
    private val data: T,
) : WitcheryInlineNetworkPacket {
    override fun type() = TYPE

    override fun apply(player: Player) {
        if (attachmentTypeKey in clientDictated) {
            player.setData(attachmentType, data)

            return
        }

        if (attachmentTypeKey !in clientMedallionUpdatable) {
            return
        }

        // Clientbound packet to modify player state, allow if the player is creative and has creative medallion
        if (!player.abilities.instabuild) {
            return
        }

        // It doesn't matter which hand holds the medallion, since the player probably has permission to do this if they have a medallion
        if (player.mainHandItem.item != WitcheryGeneralItems.CREATIVE_MEDALLION && player.offhandItem.item != WitcheryGeneralItems.CREATIVE_MEDALLION) {
            return
        }

        updateHandlers[attachmentTypeKey]?.invoke(player, data)
    }

    companion object {
        val TYPE = CustomPacketPayload.Type<SyncSelfExtendedDataPacket<*>>(
            ResourceLocation.fromNamespaceAndPath(
                WitcheryResurrected.MOD_ID,
                "sync_self_extended_data",
            ),
        )

        @Suppress("UNCHECKED_CAST")
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, SyncSelfExtendedDataPacket<*>> = object : StreamCodec<RegistryFriendlyByteBuf, SyncSelfExtendedDataPacket<*>> {
            private fun <T : Any> decodeTyped(buffer: RegistryFriendlyByteBuf, attachmentType: AttachmentType<T>, key: ResourceKey<AttachmentType<*>>): SyncSelfExtendedDataPacket<T> {
                val valueCodec = streamCodec(attachmentType, key) ?: throw UnsupportedOperationException("Attachment type ${key.location()} can not be set from the client")

                return SyncSelfExtendedDataPacket(attachmentType, key, valueCodec.decode(buffer))
            }

            override fun decode(buffer: RegistryFriendlyByteBuf): SyncSelfExtendedDataPacket<*> {
                val key = buffer.readResourceKey(NeoForgeRegistries.Keys.ATTACHMENT_TYPES)
                val attachmentType = NeoForgeRegistries.ATTACHMENT_TYPES[key] ?: throw UnsupportedOperationException("Unregistered attachment type ${key.location()}")

                return decodeTyped(buffer, attachmentType, key)
            }

            private fun <T : Any> encodeTyped(buffer: RegistryFriendlyByteBuf, value: SyncSelfExtendedDataPacket<T>) {
                val key = value.attachmentTypeKey
                val valueCodec = streamCodec(value.attachmentType, key) ?: throw UnsupportedOperationException("Attachment type ${key.location()} can not be set from the client")

                buffer.writeResourceKey(key)
                valueCodec.encode(buffer, value.data)
            }

            override fun encode(
                buffer: RegistryFriendlyByteBuf,
                value: SyncSelfExtendedDataPacket<*>,
            ) = encodeTyped(buffer, value)
        }

        fun <T : Any> from(attachmentType: DeferredHolder<AttachmentType<*>, AttachmentType<T>>, data: T) =
            SyncSelfExtendedDataPacket(attachmentType.get(), attachmentType.key!!, data)
    }
}
