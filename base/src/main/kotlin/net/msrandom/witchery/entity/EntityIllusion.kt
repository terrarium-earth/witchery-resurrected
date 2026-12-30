package net.msrandom.witchery.entity

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.sounds.SoundEvent
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.msrandom.witchery.util.getPlayer
import net.msrandom.witchery.util.playSoundAt
import java.util.*

// TODO use as one class instead of having 4
//  Can use the actual entity renderer as well
//  And also have compat for creeper overhaul
open class EntityIllusion(type: EntityType<out EntityIllusion>, world: Level?, val reflectedType: EntityType<*>) : Monster(type, world) {
    private var victimPlayer: Player? = null

    protected open val fakeLivingSound: SoundEvent?
        get() = null

    init {
        goalSelector.addGoal(1, FloatGoal(this))
        goalSelector.addGoal(2, MeleeAttackGoal(this, 1.0, false))
        goalSelector.addGoal(3, RandomStrollGoal(this, 0.8))
        goalSelector.addGoal(4, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(5, RandomLookAroundGoal(this))
        targetSelector.addGoal(1, NearestAttackableTargetGoal(this, Player::class.java, 0, true, false, null))
    }

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) = 0f

    override fun getAmbientSoundInterval(): Int {
        return super.getAmbientSoundInterval() * 2
    }

    override fun getTarget(): LivingEntity? {
        if (victimPlayer == null) {
            victimPlayer = level().getPlayer(victimId)
        }
        return victimPlayer
    }

    override fun getMaxFallDistance(): Int {
        return if (getTarget() == null) 3 else 3 + (this.health - 1.0f).toInt()
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(VICTIM, Optional.empty())
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        val victimId = victimId
        if (victimId != null) {
            tag.putUUID("Victim", victimId)
        }
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        if (tag.contains("Victim")) {
            victimId = tag.getUUID("Victim")
        }
    }

    var victimId: UUID?
        get() = entityData.get(VICTIM).orElse(null)
        set(victim) {
            entityData.set(VICTIM, Optional.ofNullable(victim))
        }

    override fun tick() {
        super.tick()
        if (!this.level().isClientSide) {
            if (this.level().random.nextInt(15) == 0) {
                val newHealth = this.health - 1.0f
                if (newHealth <= 0.5) {
                    this.discard()
                } else {
                    this.health = newHealth
                }
            }
            if (this.level().random.nextInt(40) == 0) {
                val sound = fakeLivingSound
                if (getTarget() is Player && sound != null && getTarget()!!.distanceToSqr(this) < 64.0) {
                    (getTarget() as Player?)!!.playSoundAt(sound, soundSource, 1f, 1f)
                }
            }
        }
    }

    override fun getAmbientSound(): SoundEvent? {
        return null
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent? {
        return null
    }

    override fun getDeathSound(): SoundEvent? {
        return null
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        return true
    }

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        return source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount)
    }

    companion object {
        private val VICTIM = SynchedEntityData.defineId(EntityIllusion::class.java, EntityDataSerializers.OPTIONAL_UUID)

        @JvmStatic
        fun createIllusionAttributes(): AttributeSupplier.Builder = createMonsterAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.ATTACK_DAMAGE, 0.0)
    }
}
