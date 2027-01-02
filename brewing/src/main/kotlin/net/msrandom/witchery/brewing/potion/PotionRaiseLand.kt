package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect
import net.minecraft.core.Direction
import net.minecraft.world.phys.AABB
import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.level.Level
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isAir

class PotionRaiseLand : MobEffect(MobEffectCategory.BENEFICIAL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) =
        affectBlock(
            source,
            thrower,
            true,
            thrower,
            targetEntity.level(),
            targetEntity.blockPosition().below(),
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
    ) =
        raiseBlock(world, position, permissionEntity, playerThrown, amplifier, 3)

    override fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        amplifier: Int,
        effectScale: Double
    ) =
        raiseBlock(world, position, permissionEntity, true, amplifier, 2)

    override fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        amplifier: Int,
    ): CauldronRitualStatus? {
        val target = ritualData.mainTarget(cauldron)
        val level = cauldron.targetLevel(target) ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        val position = target.pos
        val r = (amplifier + 1) * 2
        for (effectPoint in BlockPos.betweenClosed(position.offset(-r, -r, -r), position.offset(r, r, r))) {
            val deltaX = effectPoint.x - position.x
            val deltaZ = effectPoint.z - position.z
            if (deltaX * deltaX + deltaZ * deltaZ < r * r) {
                raiseBlock(level, effectPoint, cauldron.ritualInitiator, true, amplifier, 2)
            }
        }

        return null
    }

    private fun raiseBlock(world: Level, position: BlockPos, permissionEntity: Entity?, playerThrown: Boolean, amplifier: Int, modifier: Int) {
        var effectPoint = position
        while (!world.isAir(effectPoint.above()) && effectPoint.y < world.maxBuildHeight - 1) {
            effectPoint = effectPoint.above()
        }
        if (world.allowedToSet(permissionEntity, playerThrown, effectPoint) && world.isBlockBreakable(permissionEntity, playerThrown, effectPoint)) {
            val height = (amplifier + 1) * modifier
            if (!world.isClientSide) {
                for (i in 0 until height) {
                    val p = effectPoint.below(i)
                    val block = world.getBlockState(p)
                    if (world.allowedToSet(permissionEntity, playerThrown, p) && world.isBlockBreakable(permissionEntity, playerThrown, p)) {
                        world.removeBlock(p, false)
                        world.setBlock(p.above(height), block, 3)
                    }
                }
            }
            val bounds = AABB.encapsulatingFullBlocks(effectPoint, effectPoint.offset(1, 2, 1))
            val list = world.getEntitiesOfClass(LivingEntity::class.java, bounds)
            val x = effectPoint.x + 0.5
            val y = (effectPoint.y + height + 1).toDouble()
            val z = effectPoint.z + 0.5
            for (entity in list) {
                entity.teleportTo(x, y, z)
            }
        }
    }

    override fun isInstantenous() = true
}
