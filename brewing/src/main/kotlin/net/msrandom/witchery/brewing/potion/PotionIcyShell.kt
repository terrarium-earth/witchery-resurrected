package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.IronGolem
import net.minecraft.world.entity.monster.Blaze
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.actions.effects.GrowTreeBrewEffect.Companion.findBaseReplaceableBlock
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.entity.EntityDemon
import net.msrandom.witchery.entity.EntityEnt
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.rite.effect.RiteEffectPlaceSphere
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.isBoss
import net.msrandom.witchery.util.replaceBlock

class PotionIcyShell : WitcheryPotion(MobEffectCategory.NEUTRAL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isDelegating get() = true

    override fun onDelegate(entity: LivingEntity, effect: MobEffectInstance) {
        if (!isEntityResistant(entity)) {
            entity.addEffect(
                MobEffectInstance(
                    BrewingPotions.cold,
                    effect.duration,
                    effect.amplifier,
                    effect.isAmbient,
                    effect.isVisible,
                )
            )

            createSphere(entity.level(), effect.amplifier, entity.blockPosition(), entity, true)
        } else if (!entity.level().dimensionType().ultraWarm()) {
            replaceBlock(entity.level(), entity.blockPosition(), Blocks.WATER.defaultBlockState(), entity, true)
        }
    }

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
        createSphere(
            world,
            amplifier,
            findBaseReplaceableBlock(world, position, side, permissionEntity, playerThrown),
            permissionEntity,
            playerThrown,
        )
    }

    fun createSphere(level: Level, amplifier: Int, pos: BlockPos?, actor: Entity? = null, playerThrown: Boolean) {
        if (pos == null) {
            return
        }

        val extraRadius = if (amplifier > 3) {
            2
        } else {
            1
        }

        val iceRadius = amplifier.coerceAtMost(MAX_AMPLIFIER) + extraRadius

        CircleUtils.hollowSphere(iceRadius - 1) { x, y, z ->
            replaceBlock(level, pos.offset(x, y, z), Blocks.PACKED_ICE.defaultBlockState(), actor, playerThrown)
        }

        RiteEffectPlaceSphere.handleInnerSphere(
            pos,
            iceRadius,
            { level.getBlockState(it).`is`(Blocks.PACKED_ICE) },
            {
                val foundBlock = level.getBlockState(it)

                // TODO tag
                if ((foundBlock.`is`(Blocks.WATER) || foundBlock.`is`(BrewingBlocks.gasBrew) || foundBlock.`is`(BrewingBlocks.liquidBrew)) && level.checkPermissions(actor, it, playerThrown)) {
                    level.setBlockAndUpdate(it, Blocks.AIR.defaultBlockState())
                }
            }
        )
    }

    companion object {
        private const val MAX_AMPLIFIER = 6

        // TODO Tag
        @JvmStatic
        fun isEntityResistant(entity: LivingEntity) = entity is EntityDemon ||
            entity is Blaze ||
            entity.isBoss ||
            entity is EntityEnt ||
            entity is IronGolem
    }
}
