package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.tags.FluidTags
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.block.BlockWitchLilyPad
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isAir

class PotionLilify : MobEffect(MobEffectCategory.BENEFICIAL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun applyInstantenousEffect(source: Entity?, indirectSource: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) =
        affectBlock(
            source,
            indirectSource,
            true,
            indirectSource,
            targetEntity.level(),
            targetEntity.blockPosition(),
            Direction.UP,
            1,
            amplifier,
            effectScale
        )

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        effectScale: Double,
        strengthModifier: Int
    ) {
        var effectPosition = position.relative(side)
        while ((!world.getFluidState(effectPosition).`is`(FluidTags.WATER) || !world.isAir(effectPosition.above())) && effectPosition.y < world.maxBuildHeight - 1) {
            effectPosition = effectPosition.above()
        }
        if (world.getFluidState(effectPosition).`is`(FluidTags.WATER) && world.isAir(effectPosition.above()) && world.isBlockBreakable(permissionEntity, playerThrown, effectPosition.above())) {
            world.setBlock(effectPosition.above(), BrewingBlocks.spreadingLily.defaultBlockState().setValue(BlockWitchLilyPad.GROWTH, amplifier), 3)
        }
    }

    override fun isInstantenous() = true
}
