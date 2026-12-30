package net.msrandom.witchery.brewing.actions

import net.minecraft.core.HolderSet
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.checkPermissions

class ExplodeBrewAction(nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean) :
    BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.explode

    override fun isCauldronReady(cauldron: AbstractTileEntityWitchCauldron) = true

    override fun updateCauldron(cauldron: AbstractTileEntityWitchCauldron, item: ItemEntity?) {
        val pos = cauldron.blockPos
        val level = cauldron.level!!

        val bounds = AABB(
            pos.x - 5.125,
            pos.y - 5.125,
            pos.z - 5.125,
            pos.x + 5.125,
            pos.y + 5.125,
            pos.z + 5.125,
        )

        val thrower = item?.owner
            ?: level.getEntitiesOfClass(Player::class.java, bounds)
                .minBy { pos.distToCenterSqr(it.position()) }

        if (thrower != null && cauldron.isFull && level.checkPermissions(thrower, pos, true)) {
            level.explode(
                thrower,
                0.5 + pos.x,
                1.5 + pos.y,
                0.5 + pos.z,
                (cauldron.size() * 0.5f + 1.0f).coerceAtMost(10.0f),
                Level.ExplosionInteraction.NONE,
            )

            level.addNewParticles(
                ParticleTypes.SMOKE,
                pos.x + 0.5,
                pos.y + 0.6,
                pos.z + 0.5,
                xOffset = 0.5,
            )

            cauldron.clearCauldron()
            item?.discard()
        }
    }
}
