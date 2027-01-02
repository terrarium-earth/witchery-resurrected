package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ambient.Bat
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.init.withoutLoot
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch

class PotionBatBurst : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get(): Boolean {
        return false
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
        val count = amplifier + if (effectScale != 1.0 || strengthModifier < 0) 1 else 10
        explodeBats(world, position, side, count)
    }

    override fun applyInstantenousEffect(source: Entity?, indirectSource: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        // TODO (mutations)
        if (/*targetEntity !is EntityOwl && */targetEntity !is Bat) {
            if (effectScale == 1.0) {
                explodeBats(targetEntity.level(), targetEntity.blockPosition(), Direction.UP, amplifier + 10)
            } else if (targetEntity.level().random.nextInt(20) == 0) {
                explodeBats(targetEntity.level(), targetEntity.blockPosition(), Direction.UP, amplifier + 1)
            }
        }
    }

    private fun explodeBats(world: Level, pos: BlockPos, side: Direction, bats: Int) {
        val batPos = pos.relative(side)

        repeat(bats) {
            val bat = EntityType.BAT.create(world)!!
            bat.withoutLoot()
            bat.moveTo(batPos.x + 0.5, batPos.y.toDouble(), batPos.z + 0.5, 0.0f, 0.0f)
            world.addFreshEntity(bat)
        }

        world.playSound(null, batPos.x + 0.5, batPos.y + 0.5, batPos.z + 0.5, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.5f, world.randomPitch)
        world.addNewParticles(ParticleTypes.POOF, batPos.x + 0.5, batPos.y + 0.5, batPos.z + 0.5, xOffset = 3.0, yOffset = 3.0)
    }

    override fun isInstantenous() = true
}
