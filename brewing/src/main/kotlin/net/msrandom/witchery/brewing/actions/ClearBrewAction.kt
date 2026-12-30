package net.msrandom.witchery.brewing.actions

import net.minecraft.core.HolderSet
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.util.addNewParticles

class ClearBrewAction(nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.clear

    override fun isCauldronReady(cauldron: AbstractTileEntityWitchCauldron) = true

    override fun updateCauldron(cauldron: AbstractTileEntityWitchCauldron, item: ItemEntity?) {
        val pos = cauldron.blockPos

        cauldron.level!!.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1f, 2f)
        cauldron.level!!.addNewParticles(ParticleTypes.SMOKE, pos.x + 0.5, pos.y + 0.6, pos.z + 0.5, xOffset = 0.5)
        cauldron.clearCauldron()
    }
}
