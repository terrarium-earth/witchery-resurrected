package net.msrandom.witchery.ritual

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch

class FindStructureRitual : SmallRitual(
    RitualCircle.Companion[WitcheryBlocks.GLYPH_RITUAL, 0],
    WitcheryIngredientItems::ATTUNED_STONE,
    WitcheryGeneralItems::subduedSpirit
) {
    override fun activate(level: Level, item: ItemEntity, stack: ItemStack, position: BlockPos): Result {
        stack.shrink(1)

        val spirit = WitcheryEntities.villageSpirit.create(level)!!

        spirit.moveTo(item.position(), item.yRot, item.xRot)

        level.addNewParticles(
            ParticleTypes.INSTANT_EFFECT,
            spirit.x,
            spirit.y,
            spirit.z,
            0.0,
            20,
            1.0,
            spirit.bbHeight.toDouble()
        )

        spirit.targetStructure()
        level.addFreshEntity(spirit)

        if (!stack.isEmpty) {
            level.addFreshEntity(ItemEntity(level, item.x, item.y, item.z, stack))
        }

        level.playSound(
            null,
            item.blockPosition(),
            SoundEvents.ITEM_PICKUP,
            SoundSource.BLOCKS,
            0.5f,
            level.randomPitch
        )

        return Result.EXPLODE
    }
}
