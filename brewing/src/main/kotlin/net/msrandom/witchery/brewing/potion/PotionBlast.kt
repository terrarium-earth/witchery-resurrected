package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.util.checkPermissions

class PotionBlast : MobEffect(MobEffectCategory.BENEFICIAL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    private val explosionInteraction = Level.ExplosionInteraction.TNT // TODO Is this right?

    override fun isInstantenous() = true

    override fun applyInstantenousEffect(source: Entity?, indirectSource: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if ((effectScale == 1.0 || targetEntity.level().random.nextDouble() < effectScale * 0.2) &&
            targetEntity.level().checkPermissions(indirectSource, targetEntity.blockPosition(), true)
        ) {
            targetEntity.level().explode(indirectSource, targetEntity.x, targetEntity.y, targetEntity.z, amplifier.toFloat(), explosionInteraction)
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
        strengthModifier: Int
    ) {
        if (world.checkPermissions(permissionEntity, position, playerThrown)) {
            world.explode(thrower, position.x + side.stepX + 0.5, position.y + side.stepY + 0.5, position.z + side.stepZ + 0.5, amplifier.toFloat(), explosionInteraction)
        }
    }
}
