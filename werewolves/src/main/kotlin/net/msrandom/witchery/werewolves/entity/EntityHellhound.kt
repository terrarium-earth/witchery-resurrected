package net.msrandom.witchery.werewolves.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.AbstractSkeleton
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.hoglin.Hoglin
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import net.minecraft.world.entity.monster.piglin.PiglinAi
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.util.minus
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.util.rangeTo
import net.msrandom.witchery.werewolves.mixin.PiglinCanHuntAccessor

class EntityHellhound(type: EntityType<EntityHellhound>, world: Level) : Monster(type, world) {
    companion object {
        @JvmStatic
        private val CONVERTING = SynchedEntityData.defineId(EntityHellhound::class.java, EntityDataSerializers.BOOLEAN)
    }

    private var isWet = false
    private var isShaking = false
    private var shakeAnim = 0f
    private var shakeAnimO = 0f
    private var conversionTime = 0

    val isConverting: Boolean get() = entityData[CONVERTING]

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        goalSelector.addGoal(1, FloatGoal(this))
        goalSelector.addGoal(2, LeapAtTargetGoal(this, 0.4f))
        goalSelector.addGoal(3, MeleeAttackGoal(this, 1.0, true))
        goalSelector.addGoal(4, RandomStrollGoal(this, 1.0))
        goalSelector.addGoal(5, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(5, RandomLookAroundGoal(this))

        targetSelector.addGoal(1, object : HurtByTargetGoal(this, AbstractPiglin::class.java) {
            init {
                setAlertOthers()
            }

            override fun alertOthers() {
                val attacker = mob.lastHurtByMob!!
                val within = followDistance
                val searchBounds = AABB.unitCubeFromLowerCorner(mob.position()).inflate(within, 10.0, within)

                val nearby = mob.level().getEntitiesOfClass(Monster::class.java, searchBounds) {
                    EntitySelector.NO_SPECTATORS.test(it) && (it is EntityHellhound || it is AbstractPiglin)
                }

                for (other in nearby) {
                    if (mob === other) {
                        continue
                    }

                    if (other.target != null) {
                        continue
                    }

                    if (other.isAlliedTo(attacker)) {
                        continue
                    }

                    alertOther(other, attacker)
                }
            }

            override fun alertOther(mob: Mob, target: LivingEntity) {
                if (mob is AbstractPiglin) {
                    if (target.type != EntityType.HOGLIN || (mob as PiglinCanHuntAccessor).callCanHunt() && (target as Hoglin).canBeHunted()) {
                        PiglinAi.setAngerTargetIfCloserThanCurrent(mob, target)
                    }
                } else {
                    super.alertOther(mob, target)
                }
            }
        })

        targetSelector.addGoal(3, NearestAttackableTargetGoal(this, Player::class.java, 10, true, false) {
            it.distanceToSqr(this) < 25.0
        })

        // TODO (vampires)
        // targetSelector.addGoal(4, NearestAttackableTargetGoal(this, EntityElle::class.java, 10, true, false, predicate))

        targetSelector.addGoal(5, NearestAttackableTargetGoal(this, AbstractSkeleton::class.java, true))
    }

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) = 0f
    override fun getArmorValue() = (super.getArmorValue() + 2).coerceAtMost(20)

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(CONVERTING, false)
    }

    private fun convertToWolf() {
        val wolf = EntityType.WOLF.create(level())!!
        wolf.copyPosition(this)
        wolf.finalizeSpawn(level() as ServerLevelAccessor, level().getCurrentDifficultyAt(wolf.blockPosition()), MobSpawnType.CONVERSION, null)
        discard()
        level().addFreshEntity(wolf)
        wolf.addEffect(MobEffectInstance(MobEffects.CONFUSION, 200, 0))
        level().levelEvent(LevelEvent.SOUND_DRAGON_FIREBALL, blockPosition(), 0)
    }

    public override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        val stack = player.getItemInHand(hand)
        if (!stack.isEmpty && stack.item === Items.GOLDEN_APPLE && hasEffect(MobEffects.WEAKNESS)) {
            stack.consume(1, player)
            if (!level().isClientSide) {
                startConversion(random.nextInt(1000) + 3600)
            }
            return InteractionResult.sidedSuccess(level().isClientSide)
        }
        return InteractionResult.PASS
    }

    override fun playStepSound(pos: BlockPos, state: BlockState) {
        playSound(SoundEvents.WOLF_STEP, 0.15f, 1.0f)
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)

        val conversionTime = if (isConverting) {
            conversionTime
        } else {
            -1
        }

        compound.putInt("ConversionTime", conversionTime)
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        if (compound.contains("ConversionTime") && compound.getInt("ConversionTime") != -1) {
            startConversion(compound.getInt("ConversionTime"))
        }
    }

    private fun startConversion(time: Int) {
        conversionTime = time
        entityData[CONVERTING] = true
        removeEffect(MobEffects.WEAKNESS)
        addEffect(MobEffectInstance(MobEffects.DAMAGE_BOOST, time, (level().difficulty.id - 1).coerceAtMost(0)))
    }

    // TODO This is copied from the zombie villager. Should it be something else?
    private val conversionProgress: Int
        get() {
            var i = 1
            if (random.nextFloat() < 0.01f) {
                val p: BlockPos = blockPosition()
                for (pos in p - 4..p + 4) {
                    val block = level().getBlockState(pos).block
                    if ((block === Blocks.IRON_BARS || block is BedBlock) && random.nextFloat() < 0.3f) {
                        i++
                    }
                }
            }
            return i
        }

    override fun getAmbientSound(): SoundEvent? = SoundEvents.WOLF_GROWL
    override fun getHurtSound(damageSource: DamageSource): SoundEvent? = SoundEvents.WOLF_HURT
    override fun getDeathSound(): SoundEvent? = SoundEvents.WOLF_DEATH
    override fun getSoundVolume(): Float = 0.4f

    override fun aiStep() {
        super.aiStep()
        if (!level().isClientSide && !isRemoved && isWet && !isShaking && !isPathFinding && onGround()) {
            isShaking = true
            shakeAnim = 0.0f
            shakeAnimO = 0.0f
            level().broadcastEntityEvent(this, EntityEvent.SHAKE_WETNESS)
        }
    }

    override fun tick() {
        if (!level().isClientSide && isConverting) {
            val i = conversionProgress
            conversionTime -= i
            if (conversionTime <= 0) {
                convertToWolf()
            }
        }
        super.tick()
        if (isAlive) {
            if (isInWaterRainOrBubble) {
                isWet = true
                isShaking = false
                shakeAnim = 0.0f
                shakeAnimO = 0.0f
            } else if ((isWet || isShaking) && isShaking) {
                if (shakeAnim == 0.0f) {
                    playSound(
                        SoundEvents.WOLF_SHAKE,
                        soundVolume,
                        (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f
                    )
                }
                shakeAnimO = shakeAnim
                shakeAnim += 0.05f
                if (shakeAnimO >= 2.0f) {
                    isWet = false
                    isShaking = false
                    shakeAnimO = 0.0f
                    shakeAnim = 0.0f
                }

                if (shakeAnim > 0.4f) {
                    val y = boundingBox.minY.toFloat()
                    val particleCount = (Mth.sin((shakeAnim - 0.4f) * Math.PI.toFloat()) * 7.0f).toInt()
                    val movement = deltaMovement

                    repeat(particleCount) {
                        val offsetX = (random.nextFloat() * 2.0f - 1.0f) * bbWidth * 0.5f
                        val offsetZ = (random.nextFloat() * 2.0f - 1.0f) * bbWidth * 0.5f
                        level().addParticle(ParticleTypes.SPLASH, x + offsetX, y + 0.8, z + offsetZ, movement.x, movement.y, movement.z)
                    }
                }
            }

            if (level().isClientSide && tickCount % 2 == 0) {
                level().addParticle(
                    ParticleTypes.FLAME,
                    x - bbWidth * 0.35 + level().random.nextDouble() * bbWidth * 0.7,
                    0.5 + y + level().random.nextDouble() * (bbHeight - 0.1),
                    z - bbWidth * 0.35 + level().random.nextDouble() * bbWidth * 0.7,
                    0.0,
                    0.0,
                    0.0,
                )
            }
        }
    }

    fun getShakeAngle(partialTicks: Float, offset: Float): Float {
        var shakeProgress = (shakeAnimO + (shakeAnim - shakeAnimO) * partialTicks + offset) / 1.8f
        if (shakeProgress < 0.0f) {
            shakeProgress = 0.0f
        } else if (shakeProgress > 1.0f) {
            shakeProgress = 1.0f
        }
        return Mth.sin(shakeProgress * Math.PI.toFloat()) * Mth.sin(shakeProgress * Math.PI.toFloat() * 11.0f) * 0.15f * Math.PI.toFloat()
    }

    override fun getEyeY() = position().y + bbHeight * 0.8

    override fun doHurtTarget(entity: Entity): Boolean {
        val hurt = super.doHurtTarget(entity)
        if (hurt) {
            val difficultyIndex = level().difficulty.id
            if (random.nextFloat() < difficultyIndex * 0.1f) {
                entity.igniteForSeconds(difficultyIndex * 2f)
            }
        }
        return hurt
    }

    override fun handleEntityEvent(id: Byte) {
        if (id == EntityEvent.SHAKE_WETNESS) {
            isShaking = true
            shakeAnim = 0.0f
            shakeAnimO = 0.0f
        } else {
            super.handleEntityEvent(id)
        }
    }

    override fun removeWhenFarAway(distanceToClosestPlayer: Double) = !isConverting
}
