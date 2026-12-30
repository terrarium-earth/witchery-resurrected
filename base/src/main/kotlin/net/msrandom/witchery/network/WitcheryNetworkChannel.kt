package net.msrandom.witchery.network

import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.msrandom.witchery.network.book.PacketSyncBiomesBook
import net.msrandom.witchery.network.book.PacketSyncCircleMagicBook
import net.msrandom.witchery.network.book.PacketSyncDynamicBook
import net.neoforged.neoforge.network.PacketDistributor
import net.neoforged.neoforge.network.registration.PayloadRegistrar

object WitcheryNetworkChannel {
    internal val packetHandlers = HashMap<CustomPacketPayload.Type<*>, (WitcheryNetworkPacket, Player) -> Unit>(16)

    @JvmStatic
    fun init(registrar: PayloadRegistrar) {
        registrar.registerServerboundMessage(SyncSelfExtendedDataPacket.TYPE, SyncSelfExtendedDataPacket.STREAM_CODEC)

        registrar.registerClientboundMessage(PacketUsePoppet.TYPE, PacketUsePoppet.STREAM_CODEC)

        registrar.registerServerboundMessage(PacketChant.TYPE, PacketChant.STREAM_CODEC)
        registrar.registerServerboundMessage(PacketSyncDynamicBook.TYPE, PacketSyncDynamicBook.STREAM_CODEC)
        registrar.registerServerboundMessage(PacketSyncCircleMagicBook.TYPE, PacketSyncCircleMagicBook.STREAM_CODEC)
        registrar.registerServerboundMessage(PacketSyncBiomesBook.TYPE, PacketSyncBiomesBook.STREAM_CODEC)
    }

    @JvmStatic
    fun <T : WitcheryInlineNetworkPacket> PayloadRegistrar.registerServerboundMessage(type: CustomPacketPayload.Type<T>, codec: StreamCodec<in RegistryFriendlyByteBuf, T>) {
        playToServer(type, codec) { packet, context ->
            packet.apply(context.player())
        }
    }

    @JvmStatic
    fun <T : WitcheryInlineNetworkPacket> PayloadRegistrar.registerInlineClientboundMessage(type: CustomPacketPayload.Type<T>, codec: StreamCodec<in RegistryFriendlyByteBuf, T>) {
        playToClient(type, codec) { packet, context ->
            packet.apply(context.player())
        }
    }

    @JvmStatic
    fun <T : WitcheryNetworkPacket> PayloadRegistrar.registerClientboundMessage(type: CustomPacketPayload.Type<T>, codec: StreamCodec<in RegistryFriendlyByteBuf, T>) {
        playToClient(type, codec) { packet, context ->
            val handler = packetHandlers[type] ?: throw IllegalStateException("No handler registered for packet type $type")

            handler(packet, context.player())
        }
    }
}

fun sendTo(packet: WitcheryNetworkPacket, player: ServerPlayer) {
    PacketDistributor.sendToPlayer(player, packet)
}

fun sendTo(player: ServerPlayer, vararg packets: WitcheryNetworkPacket) {
    val mainPacket = packets.firstOrNull()

    if (mainPacket != null) {
        val otherPackets = packets.drop(1).toTypedArray()

        PacketDistributor.sendToPlayer(player, mainPacket, *otherPackets)
    }
}

fun sendToDimension(level: Level, vararg packets: WitcheryNetworkPacket) {
    val mainPacket = packets.firstOrNull()

    if (mainPacket != null) {
        val otherPackets = packets.drop(1).toTypedArray()

        PacketDistributor.sendToPlayersInDimension(level as ServerLevel, mainPacket, *otherPackets)
    }
}

fun sendToAll(packet: WitcheryNetworkPacket) = PacketDistributor.sendToAllPlayers(packet)

fun sendToAllTracking(packet: WitcheryNetworkPacket, entity: Entity) = PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, packet)

fun sendToAllTracking(packet: WitcheryNetworkPacket, world: Level, x: Double, y: Double, z: Double, range: Double = 16.0) =
    PacketDistributor.sendToPlayersNear(world as ServerLevel, null, x, y, z, range, packet)

fun sendToAllAround(packet: WitcheryNetworkPacket, world: Level, pos: BlockPos, range: Double = 16.0) =
    PacketDistributor.sendToPlayersNear(world as ServerLevel, null, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, range, packet)

fun sendToAllAround(packet: WitcheryNetworkPacket, world: Level, x: Double, y: Double, z: Double, range: Double = 16.0) =
    PacketDistributor.sendToPlayersNear(world as ServerLevel, null, x, y, z, range, packet)
