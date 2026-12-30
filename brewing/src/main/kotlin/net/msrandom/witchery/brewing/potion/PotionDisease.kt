package net.msrandom.witchery.brewing.potion

import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isAir

class PotionDisease : WitcheryPotion(MobEffectCategory.HARMFUL, 0xB9A9FD) {
    init {
        setIncurable()
    }

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int) = duration % 40 == 4

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        if (!entity.level().isClientSide && entity.level().random.nextInt(3) == 0) {
            val pos = entity.blockPosition()
            if (entity.level().isAir(pos) && entity.level().getBlockState(pos.below()).isSolid && entity.level().isBlockBreakable(entity, true, pos)) {
                entity.level().setBlock(pos, BrewingBlocks.disease.defaultBlockState(), Block.UPDATE_ALL)
            }
        }

        return true
    }
}
