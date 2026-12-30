/*
package net.msrandom.witchery.network

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.network.FriendlyByteBuf
import net.msrandom.witchery.util.ResizingUtils.resize1

class PacketSyncEntitySize : WitcheryNetworkPacket {
    private val entityID: Int
    private val width: Float
    private val height: Float
    private val stepSize: Float
    private val eyeHeight: Float

    constructor(entity: Entity) {
        entityID = entity.entityId
        width = entity.width
        height = entity.height
        stepSize = entity.stepHeight
        eyeHeight = if (entity is Player) entity.eyeHeight else -1f
    }

    constructor(buffer: FriendlyByteBuf) {
        entityID = buffer.readVarInt()
        width = buffer.readFloat()
        height = buffer.readFloat()
        stepSize = buffer.readFloat()
        eyeHeight = buffer.readFloat()
    }

    override fun write(buffer: FriendlyByteBuf) {
        buffer.writeVarInt(entityID)
        buffer.writeFloat(width)
        buffer.writeFloat(height)
        buffer.writeFloat(stepSize)
        buffer.writeFloat(eyeHeight)
    }

    override fun apply(player: Player) {
        val entity = player.world.getEntity(entityID)
        if (entity != null) {
            entity.resize1(width, height)
            entity.stepHeight = stepSize
        }
    }
}
*/
