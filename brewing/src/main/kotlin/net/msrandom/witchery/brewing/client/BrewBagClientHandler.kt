package net.msrandom.witchery.brewing.client

import net.minecraft.client.Minecraft
import net.minecraft.core.component.DataComponents
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.msrandom.witchery.brewing.WitcheryBrewing.Companion.prepareSlot
import net.msrandom.witchery.brewing.item.BrewBagHandler
import net.msrandom.witchery.brewing.item.BrewBagSlot
import net.msrandom.witchery.brewing.network.PacketBrewPrepared
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.util.playSoundAt

object BrewBagClientHandler : BrewBagHandler {
    private const val THRESHOLD_ORTHOGONAL = 7.0f
    private const val THRESHOLD_DIAGONAL = 3.5f

    private var pitch = 0f
    private var yaw = 0f
    private var slot: BrewBagSlot? = null

    override fun draw() {
        val player = Minecraft.getInstance().player!!

        if (player.isShiftKeyDown) {
            pitch = player.xRot
            yaw = player.yHeadRot
            slot = null
            return
        }

        val yawDiff: Float = yaw - player.yHeadRot
        val pitchDiff: Float = pitch - player.xRot

        if (slot == null) {
            val slot = when {
                pitchDiff >= THRESHOLD_DIAGONAL && yawDiff <= -THRESHOLD_DIAGONAL -> BrewBagSlot.UP_RIGHT
                pitchDiff >= THRESHOLD_DIAGONAL && yawDiff >= THRESHOLD_DIAGONAL -> BrewBagSlot.UP_LEFT
                pitchDiff <= -THRESHOLD_DIAGONAL && yawDiff <= -THRESHOLD_DIAGONAL -> BrewBagSlot.DOWN_RIGHT
                pitchDiff <= -THRESHOLD_DIAGONAL && yawDiff >= THRESHOLD_DIAGONAL -> BrewBagSlot.DOWN_LEFT
                pitchDiff >= THRESHOLD_ORTHOGONAL -> BrewBagSlot.UP
                pitchDiff <= -THRESHOLD_ORTHOGONAL -> BrewBagSlot.DOWN
                yawDiff <= -THRESHOLD_ORTHOGONAL -> BrewBagSlot.RIGHT
                yawDiff >= THRESHOLD_ORTHOGONAL -> BrewBagSlot.LEFT
                else -> null
            }

            if (slot != null) {
                pitch = player.xRot
                yaw = player.yHeadRot
                this.slot = slot

                val contents = player.useItem.get(DataComponents.CONTAINER)
                if (contents != null && slot.index < contents.slots && !contents.getStackInSlot(slot.index).isEmpty) {
                    player.prepareSlot(slot)
                    sendToServer(PacketBrewPrepared(slot))
                    player.playSoundAt(SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1f)
                }
            }
        }
    }

    override fun reset() {
        val player = Minecraft.getInstance().player!!

        pitch = player.xRot
        yaw = player.yHeadRot
        slot = null
    }
}
