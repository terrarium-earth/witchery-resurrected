package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.actions.effects.GrowTreeBrewEffect.Companion.findBaseReplaceableBlock
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.canReplace

class PotionThorns : WitcheryPotion(0x943DF3), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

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
        strengthModifier: Int,
    ) {
        var effectPosition = position
        var pos: BlockPos? = null

        if (world.getBlockState(effectPosition).`is`(Blocks.CACTUS)) {
            effectPosition = effectPosition.above()
            while (world.getBlockState(effectPosition).`is`(Blocks.CACTUS)) {
                effectPosition = effectPosition.above()
            }

            if (canReplace(world, effectPosition, permissionEntity, playerThrown)) {
                pos = effectPosition
            }
        } else {
            pos = findBaseReplaceableBlock(world, effectPosition, side, permissionEntity, playerThrown)
        }

        if (pos != null) {
            var i = 0
            val height = amplifier + 3
            while (i < height && canReplace(world, pos.above(i), permissionEntity, playerThrown) && pos.y + i < world.maxBuildHeight - 1) {
                world.setBlockAndUpdate(pos.above(i), Blocks.CACTUS.defaultBlockState())
                ++i
            }
        }
    }

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        val world = entity.level()

        if (world.isClientSide) {
            return true
        }

        val entities = world.getEntitiesOfClass(LivingEntity::class.java, entity.boundingBox.inflate(0.2 + 0.1 * amplifier, 0.0, 0.2 + 0.1 * amplifier))
        for (otherEntity in entities) {
            if (otherEntity !== entity) {
                otherEntity.hurt(world.damageSources().cactus(), amplifier.coerceAtMost(10) + 1f)
            }
        }

        return true
    }

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int) = duration % 5 == 3
}
