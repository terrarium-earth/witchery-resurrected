package net.msrandom.witchery.entity.monster

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerBossEvent
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import net.minecraft.world.BossEvent
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.RangedAttackMob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.item.EntityHuntsmansSpear
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.setValue
import kotlin.math.sqrt

class EntityHornedHuntsman(type: EntityType<out EntityHornedHuntsman>, world: Level) : Monster(type, world), RangedAttackMob {
    private val bossInfo =
        ServerBossEvent(displayName, BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_6).setDarkenScreen(true) as ServerBossEvent

    private var ticksSinceTeleport = 0L

    val attackingPlayer: Player?
        get() = super.lastHurtByPlayer

    private var explosiveEntrance = false
    private var invulnerabilityTime: Int by INVULNERABILITY_TIME

    init {
        (getNavigation() as GroundPathNavigation).setCanFloat(true)
        xpReward = 70
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(INVULNERABILITY_TIME, 0)
    }

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(1, FloatGoal(this))
        goalSelector.addGoal(2, MeleeAttackGoal(this, 1.0, true))
        goalSelector.addGoal(3, MoveTowardsTargetGoal(this, 1.0, 48.0f))
        goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        goalSelector.addGoal(6, LookAtPlayerGoal(this, Player::class.java, 6.0f))
        goalSelector.addGoal(7, RandomLookAroundGoal(this))
        targetSelector.addGoal(1, HurtByTargetGoal(this))
        targetSelector.addGoal(2, NearestAttackableTargetGoal(this, Player::class.java, 0, true, false, null))
    }

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) = 0f

    override fun startSeenByPlayer(player: ServerPlayer) {
        super.startSeenByPlayer(player)
        bossInfo.addPlayer(player)
    }

    override fun stopSeenByPlayer(player: ServerPlayer) {
        super.stopSeenByPlayer(player)
        bossInfo.removePlayer(player)
    }

    override fun canUsePortal(allowPassengers: Boolean) = false

    fun causeExplosiveEntrance() {
        explosiveEntrance = true
    }

    override fun makeStuckInBlock(state: BlockState, motionMultiplier: Vec3) {}

    fun ignite() {
        invulnerabilityTime = 150
        health = maxHealth / 4.0f
    }

    override fun customServerAiStep() {
        val target = target
        isAggressive = target != null
        if (invulnerabilityTime > 0) {
            val i = invulnerabilityTime - 1
            if (i <= 0) {
                if (explosiveEntrance) {
                    level().explode(this, x, y + eyeHeight, z, 6.0f, false, Level.ExplosionInteraction.MOB)
                }
                level().globalLevelEvent(LevelEvent.SOUND_WITHER_BOSS_SPAWN, blockPosition(), 0)
            }
            invulnerabilityTime = i
            if (tickCount % 10 == 0) {
                heal(20.0f)
            }
        } else {
            super.customServerAiStep()
            if (tickCount % 20 == 0) {
                heal(1.0f)
            }
            if (!level().isClientSide && target != null) {
                if (tickCount % 20 == 0 && level().random.nextInt(5) == 0 && sensing.hasLineOfSight(target)) {
                    val distance = distanceToSqr(target.x, target.boundingBox.minY, target.z)
                    lookControl.setLookAt(target, 30.0f, 30.0f)
                    swing(InteractionHand.MAIN_HAND)
                    setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY)
                    performRangedAttack(target, Mth.sqrt(distance.toFloat()) / 30.0f)
                }
                if (tickCount % (200 + level().random.nextInt(4) * 100) == 0 && distanceToSqr(target) <= 256.0 && sensing.hasLineOfSight(target)) {
                    val wolf = EntityType.WOLF.create(level())
                    if (wolf != null) {
                        wolf.moveTo(x - 0.5 + level().random.nextDouble(), y, z - 0.5 + random.nextDouble(), yHeadRot, xRot)
                        wolf.target = target
                        wolf.addEffect(MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20000, 1), this)
                        wolf.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, randomPitch)
                        level().addFreshEntity(wolf)
                    }
                }
                if (getNavigation().isDone() && tickCount - ticksSinceTeleport > 200L) {
                    ticksSinceTeleport = tickCount.toLong()
                    teleportToEntity(target)
                }
            }
        }
        bossInfo.progress = health / maxHealth
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        val newData = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)

        setItemInHand(InteractionHand.MAIN_HAND, ItemStack(WitcheryGeneralItems.spearOfTheHuntsman))

        return newData
    }

    private fun teleportToEntity(entity: Entity) {
        val vec3d = Vec3(x - entity.x, boundingBox.minY + (bbHeight / 2.0) - entity.y + entity.eyeHeight, z - entity.z).normalize()
        val distance = 16.0
        val x = x + (random.nextDouble() - 0.5) * 8.0 - vec3d.x * distance
        val y = y + random.nextInt(16) - 8.0 - vec3d.y * distance
        val z = z + (random.nextDouble() - 0.5) * 8.0 - vec3d.z * distance
        if (randomTeleport(x, y, z, true)) {
            level().playSound(null, xo, yo, zo, SoundEvents.ENDERMAN_TELEPORT, soundSource, 1.0f, 1.0f)
            playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0f, 1.0f)
        }
    }

    override fun decreaseAirSupply(air: Int) = air

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        tag.putInt("InvulnerabilityTime", invulnerabilityTime)
        tag.putBoolean("ExplosiveEntrance", explosiveEntrance)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        invulnerabilityTime = tag.getInt("InvulnerabilityTime")
        explosiveEntrance = tag.getBoolean("ExplosiveEntrance")
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        swing(InteractionHand.MAIN_HAND)
        val flag = entity.hurt(damageSources().mobAttack(this), (random.nextInt(15) + 7).toFloat())
        if (flag) {
            setDeltaMovement(deltaMovement.x(), deltaMovement.y() + 0.4, deltaMovement.z())
        }
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f)
        return flag
    }

    override fun handleEntityEvent(id: Byte) = when (id) {
        EntityEvent.STOP_ATTACKING -> repeat(40) {
            level().addParticle(ParticleTypes.INSTANT_EFFECT, x + random.nextDouble() * 4 - 2, y + random.nextDouble() * 2, z + random.nextDouble() * 4 - 2, 0.0, 0.0, 0.0)
        }
        EntityEvent.TAMING_FAILED -> repeat(40) {
            level().addParticle(ParticleTypes.PORTAL, x + random.nextDouble() * 4 - 2, y + random.nextDouble() * 2, z + random.nextDouble() * 4 - 2, 0.0, 0.0, 0.0)
        }
        else -> super.handleEntityEvent(id)
    }

    override fun getLightLevelDependentMagicValue() = 1.0f
    override fun getAmbientSound(): SoundEvent? = SoundEvents.ENDER_DRAGON_GROWL
    override fun getHurtSound(source: DamageSource): SoundEvent? = SoundEvents.ZOMBIE_HORSE_HURT
    override fun getDeathSound(): SoundEvent? = SoundEvents.WITHER_DEATH
    override fun playStepSound(pos: BlockPos, block: BlockState) = playSound(SoundEvents.IRON_GOLEM_STEP, 1.0f, 1.0f)
    override fun removeWhenFarAway(distance: Double) = false

    override fun performRangedAttack(target: LivingEntity, distanceFactor: Float) {
        val spear = EntityHuntsmansSpear(level(), this, mainHandItem, WitcheryGeneralItems.spearOfTheHuntsman.defaultInstance)
        val x = target.x - x
        val y = target.boundingBox.minY - spear.y + target.bbHeight / 3.0
        val z = target.z - z
        val distance = sqrt(x * x + z * z)
        spear.shoot(x, y + distance * 0.2, z, 1.6f, (14 - level().difficulty.id * 4f))
        spear.baseDamage = distanceFactor * 8.0f + random.nextGaussian() * 0.25f + level().difficulty.id * 0.11f
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f / (random.nextFloat() * 0.4f + 0.8f))
        level().addFreshEntity(spear)
    }

    override fun dropCustomDeathLoot(level: ServerLevel, damageSource: DamageSource, recentlyHit: Boolean) {
    }

    override fun getCurrentSwingDuration() = super.getCurrentSwingDuration() + 4

    companion object {
        private val INVULNERABILITY_TIME = SynchedEntityData.defineId(EntityHornedHuntsman::class.java, EntityDataSerializers.INT)
    }
}
