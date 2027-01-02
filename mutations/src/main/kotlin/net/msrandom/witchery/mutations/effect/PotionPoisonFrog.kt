package net.msrandom.witchery.mutations.effect

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.animal.FrogVariant
import net.minecraft.world.entity.animal.frog.Frog
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.entity.PoisonFrog.setPoisonTimer
import net.msrandom.witchery.potion.WitcheryPotion

// TODO Move to base module
class PotionPoisonFrog(val variant: ResourceKey<FrogVariant>) : WitcheryPotion(MobEffectCategory.HARMFUL, 0) {
    override val isFilterable get() = false

    override fun applyInstantenousEffect(
        source: Entity?,
        thrower: Entity?,
        targetEntity: LivingEntity,
        amplifier: Int,
        health: Double,
    ) {
        if ((targetEntity is Frog || health < 1.0) && targetEntity.random.nextDouble() >= health * 0.2) {
            return
        }

        val frog = EntityType.FROG.create(targetEntity.level())!!

        frog.moveTo(targetEntity.x, targetEntity.y + targetEntity.bbHeight + 1.0, targetEntity.z, 0.0f, 0.0f)
        frog.setPoisonTimer(amplifier * 40 + 60)

        frog.brain.setMemory(MemoryModuleType.ATTACK_TARGET, targetEntity)

        frog.finalizeSpawn(
            frog.level() as ServerLevelAccessor,
            frog.level().getCurrentDifficultyAt(frog.blockPosition()),
            MobSpawnType.TRIGGERED,
            null,
        )

        BuiltInRegistries.FROG_VARIANT.getHolder(variant).ifPresent(frog::setVariant)

        targetEntity.level().addFreshEntity(frog)
    }

    override fun isInstantenous() = true
}

class BrewPoisonFrogs(private val getEffect: () -> PotionPoisonFrog) : WitcheryBrewPotion {
    override val effect: MobEffect
        get() = getEffect()

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        level: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        effectScale: Double,
        strengthModifier: Int
    ) {
        val frog = EntityType.FROG.create(level)!!
        frog.moveTo(position.x + 0.5, position.y + 2.5, position.z + 0.5, 0.0f, 0.0f)
        frog.setPoisonTimer(amplifier * 40 + 60)

        frog.finalizeSpawn(frog.level() as ServerLevelAccessor, frog.level().getCurrentDifficultyAt(frog.blockPosition()), MobSpawnType.TRIGGERED, null)

        BuiltInRegistries.FROG_VARIANT.getHolder(getEffect().variant).ifPresent(frog::setVariant)

        level.addFreshEntity(frog)
    }

    companion object {
        fun register() {
            WitcheryBrewPotion.register(MutationMobEffects.poisonFrogs) { BrewPoisonFrogs(MutationMobEffects.poisonFrogs::get) }
            WitcheryBrewPotion.register(MutationMobEffects.coldPoisonFrogs) { BrewPoisonFrogs(MutationMobEffects.coldPoisonFrogs::get) }
            WitcheryBrewPotion.register(MutationMobEffects.warmPoisonFrogs) { BrewPoisonFrogs(MutationMobEffects.warmPoisonFrogs::get) }
        }
    }
}
