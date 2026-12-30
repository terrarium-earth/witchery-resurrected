package net.msrandom.witchery.entity.monster

import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.msrandom.witchery.init.WitcheryGameEvents
import net.msrandom.witchery.item.ItemEarmuffs

class EntityMandrake(type: EntityType<out EntityMandrake>, world: Level) : Monster(type, world) {
    init {
        xpReward = 0
    }

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        goalSelector.addGoal(1, FloatGoal(this))
        goalSelector.addGoal(2, MeleeAttackGoal(this, 1.0, false))
        goalSelector.addGoal(3, RandomStrollGoal(this, 0.8))
        goalSelector.addGoal(4, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(5, RandomLookAroundGoal(this))
        targetSelector.addGoal(1, NearestAttackableTargetGoal(this, Player::class.java, true))
        targetSelector.addGoal(2, HurtByTargetGoal(this))
    }

    override fun getMaxFallDistance() = if (target == null) {
        3
    } else {
        3 + (this.health - 1.0f).toInt()
    }

    override fun playAmbientSound() {
        super.playAmbientSound()
        level().gameEvent(this, WitcheryGameEvents.MANDRAKE_SCREAM, position())
    }

    override fun getAmbientSound(): SoundEvent? = SoundEvents.GHAST_SCREAM
    override fun getHurtSound(damageSource: DamageSource): SoundEvent? = SoundEvents.GHAST_SCREAM
    override fun getDeathSound(): SoundEvent? = SoundEvents.GHAST_DEATH

    override fun doHurtTarget(entity: Entity): Boolean {
        if (!level().isClientSide && entity is Player) {
            level().gameEvent(entity, WitcheryGameEvents.MANDRAKE_SCREAM, position())

            if (!entity.hasEffect(MobEffects.CONFUSION) && !ItemEarmuffs.isHelmWorn(entity)) {
                entity.addEffect(MobEffectInstance(MobEffects.CONFUSION, 300, 1), this)
            }
        }
        return true
    }

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) = 0f
}
