package net.msrandom.witchery.brewing.entity

import net.minecraft.core.Holder
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerBossEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.Mth
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.BossEvent
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.RangedAttackMob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.brewing.sound.BrewingSounds
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.init.*
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.potion.WitcheryPotion.Companion.isCurable
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.*

class EntityLeonard(type: EntityType<EntityLeonard>, world: Level) : Monster(type, world), RangedAttackMob {
    private val bossInfo = ServerBossEvent(displayName, BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_12)
        .setDarkenScreen(true) as ServerBossEvent

    private var isImmune = false
    private var spawnDelay = 0
    private var scaleResetTime: Long = 0

    var invulnerabilityTicks = 0

    private val isLarge
        get() = getAttribute(Attributes.SCALE)?.hasModifier(LOW_HEALTH_SCALE_MODIFIER.id) == true

    init {
        this.xpReward = 100
    }

    override fun registerGoals() {
        super.registerGoals()
        this.goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(1, FloatGoal(this))
        this.goalSelector.addGoal(2, RangedAttackGoal(this, 1.0, 20, 30.0f))
        this.goalSelector.addGoal(3, RandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(4, LookAtPlayerGoal(this, Player::class.java, 6.0f))
        this.goalSelector.addGoal(5, RandomLookAroundGoal(this))
        this.targetSelector.addGoal(1, HurtByTargetGoal(this))
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
    }

    override fun startSeenByPlayer(player: ServerPlayer) {
        super.startSeenByPlayer(player)
        this.bossInfo.addPlayer(player)
    }

    override fun stopSeenByPlayer(player: ServerPlayer) {
        super.stopSeenByPlayer(player)
        this.bossInfo.removePlayer(player)
    }

    override fun canUsePortal(allowPassengers: Boolean): Boolean {
        return false
    }

    override fun getArmorValue(): Int {
        return 0
    }

    override fun makeStuckInBlock(state: BlockState, motionMultiplier: Vec3) {
    }

    private fun applyRandomEffect(player: Player) {
        val effectChance = random.nextFloat()

        if (effectChance >= 0.7f) {
            val effectsToRemove = mutableListOf<Holder<MobEffect>>()
            val effects = player.activeEffects

            for (effect in effects) {
                val potion = effect.effect
                if (!WitcheryPotion.isBad(potion.value()) && isCurable(effect)) {
                    effectsToRemove.add(potion)
                }
            }

            for (effect in effectsToRemove) {
                player.removeEffect(effect)
            }

            return
        }

        val effect = if (effectChance < 0.1f) {
            BrewingPotions.overheating
        } else if (effectChance < 0.4f) {
            BrewingPotions.sinking
        } else {
            WitcheryMobEffects.insanity
        }

        player.addEffect(MobEffectInstance(effect, 1200, 3), this)

        playSound(
            SoundEvents.NOTE_BLOCK_HARP.value(),
            0.5f,
            this.randomPitch
        )

        level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)
    }

    override fun customServerAiStep() {
        if (this.invulnerabilityTicks > 0) {
            val i = this.invulnerabilityTicks - 1

            if (i <= 0) {
                this.level().globalLevelEvent(LevelEvent.SOUND_WITHER_BOSS_SPAWN, this.blockPosition(), 0)
            }

            this.invulnerabilityTicks = i

            if (this.tickCount % 10 == 0) {
                this.heal(this.maxHealth * 0.75f / 15.0f)
            }

            this.bossInfo.setProgress(this.health / this.maxHealth)

            return
        }

        super.customServerAiStep()

        if (this.tickCount % 20 == 0) {
            this.heal(1.0f)
        }
        if (this.tickCount % 20 == 0 && this.level().random.nextInt(5) == 0 && (target != null || lastAttacker != null)) {
            if (!this.level().isClientSide) {
                val players = mortalCoilAffectedPlayers()
                var hexed = false

                for (player in players) {
                    if (
                        distanceToSqr(player.x, this.y, player.z,) <= MORTAL_COIL_EFFECT_RADIUS * MORTAL_COIL_EFFECT_RADIUS &&
                        !player.isRemoved &&
                        player.health > 0.0f &&
                        !player.hasEffect(BrewingPotions.mortalCoil)
                    ) {
                        hexed = true
                        player.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, player.randomPitch)
                        level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                        player.addEffect(MobEffectInstance(BrewingPotions.mortalCoil, 1800), this)
                    }
                }

                if (hexed) {
                    playSound(SoundEvents.NOTE_BLOCK_HARP.value(), 0.5f, level().randomPitch)
                    level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)
                } else if (this.level().random.nextInt(5) == 1 && !players.isEmpty()) {
                    val player = players[this.level().random.nextInt(players.size)]

                    if (this.distanceToSqr(player.x, this.y, player.z) <= 1600.0 && !player.isRemoved && player.health > 0.0f) {
                        level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                        player.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, randomPitch)

                        applyRandomEffect(player)
                    }
                }
            }
        }

        if (this.tickCount % 20 != 2) {
            this.bossInfo.setProgress(this.health / this.maxHealth)

            return
        }

        if (this.level().random.nextInt(5) == 0) {
            CircleUtils.filledSphere(4) { x, y, z ->
                val pos = blockPosition().offset(x, y + 2, z)
                val state = level().getBlockState(pos)
                if (state.`is`(BrewingBlocks.gasBrew) || state.`is`(BrewingBlocks.liquidBrew)) {
                    level().setBlock(pos, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL)
                }
            }
        }

        if (this.health >= this.maxHealth * 0.5) {
            this.isImmune = false
            getAttribute(WitcheryEntityAttributes.playerTouchOfDeathDamageCap)?.removeModifier(IMMUNITY_TOUCH_OF_DEATH_DAMAGE_CAP_RESET_MODIFIER)
            this.bossInfo.setProgress(this.health / this.maxHealth)
            return
        }

        if (this.health < this.maxHealth * 0.25 && this.level().random.nextInt(3) == 1) {
            getAttribute(Attributes.SCALE)?.addOrReplacePermanentModifier(LOW_HEALTH_SCALE_MODIFIER)
            scaleResetTime = level().gameTime + 1200
        }

        val spawnDelay = 10
        val radius = 15
        val verticalRadius = 5.0
        val bounds2 = AABB(
            this.x - radius,
            this.y - verticalRadius,
            this.z - radius,
            this.x + radius,
            this.z + verticalRadius,
            this.z + radius
        )

        val souls = this.level().getEntitiesOfClass(LostSoul::class.java, bounds2)
        if (souls.isNotEmpty()) {
            this.isImmune = true

            getAttribute(WitcheryEntityAttributes.playerTouchOfDeathDamageCap)?.addOrUpdateTransientModifier(IMMUNITY_TOUCH_OF_DEATH_DAMAGE_CAP_RESET_MODIFIER)

            this.bossInfo.setProgress(this.health / this.maxHealth)

            return
        }

        this.isImmune = false
        getAttribute(WitcheryEntityAttributes.playerTouchOfDeathDamageCap)?.removeModifier(IMMUNITY_TOUCH_OF_DEATH_DAMAGE_CAP_RESET_MODIFIER)

        if (--this.spawnDelay <= 0) {
            this.removeCoilEffects(15.0, verticalRadius)
            this.spawnDelay = spawnDelay

            var spawned = 0
            repeat(4 + this.level().random.nextInt(2)) {
                val soul = level().summonEntity(BrewingEntities.lostSoul, MobSpawnType.MOB_SUMMONED, blockPosition().above(), 1, 4) {
                    level().playSound(
                        null,
                        x,
                        y,
                        z,
                        SoundEvents.ITEM_PICKUP,
                        soundSource,
                        0.5f,
                        randomPitch,
                    )

                    level().addNewParticles(
                        ParticleTypes.SMOKE,
                        x,
                        y,
                        z,
                        0.0,
                        20,
                        1.0,
                        bbHeight.toDouble(),
                    )

                    setLifetime(level().random.nextInt(30) * 20 + 60)
                }

                if (soul != null) {
                    ++spawned
                }
            }

            for (i in spawned..2) {
                level().summonEntity(BrewingEntities.lostSoul, MobSpawnType.MOB_SUMMONED, blockPosition().above(), 0, 0) {
                    level().playSound(
                        null,
                        x,
                        y,
                        z,
                        SoundEvents.ITEM_PICKUP,
                        soundSource,
                        0.5f,
                        level().randomPitch,
                    )

                    level().addNewParticles(
                        ParticleTypes.SMOKE,
                        x,
                        y,
                        z,
                        0.0,
                        20,
                        1.0,
                        bbHeight.toDouble(),
                    )

                    setLifetime(level().random.nextInt(30) * 20 + 60)
                }
            }
        }

        this.bossInfo.setProgress(this.health / this.maxHealth)
    }

    override fun canBeAffected(effectInstance: MobEffectInstance): Boolean {
        return effectInstance.effect != BrewingPotions.resizing && super.canBeAffected(effectInstance)
    }

    override fun die(source: DamageSource) {
        super.die(source)
        this.removeCoilEffects()
    }

    private fun mortalCoilAffectedPlayers(radius: Double = MORTAL_COIL_EFFECT_RADIUS, verticalRadius: Double = MORTAL_COIL_EFFECT_RADIUS): List<Player> = level().getEntitiesOfClass(Player::class.java, AABB(
        this.x - radius,
        this.y - verticalRadius,
        this.z - radius,
        this.x + radius,
        this.y + verticalRadius,
        this.z + radius,
    ))

    private fun removeCoilEffects(radius: Double = MORTAL_COIL_EFFECT_RADIUS, verticalRadius: Double = MORTAL_COIL_EFFECT_RADIUS) {
        val players = mortalCoilAffectedPlayers(radius, verticalRadius)

        for (player in players) {
            if (!player.isRemoved && player.health > 0.0f && player.hasEffect(BrewingPotions.mortalCoil)) {
                player.removeEffect(BrewingPotions.mortalCoil)
            }
        }
    }

    override fun decreaseAirSupply(air: Int): Int {
        return air
    }

    override fun hurt(source: DamageSource, damage: Float): Boolean {
        if (source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, damage)
        }

        if (isImmune) {
            return false
        }

        if (!source.`is`(DamageTypes.PLAYER_ATTACK)) {
            return false
        }

        // TODO Use damage cap attribute
        if (this.health < this.maxHealth * 0.25) {
            val max = if (isLarge) {
                1.0
            } else {
                4.0
            }

            return super.hurt(source, damage.capAround(max))
        }

        return super.hurt(source, damage.capAround(12.0))
    }

    override fun getJumpPower(): Float {
        if (isLarge) {
            return super.getJumpPower() * 2f
        }

        return super.getJumpPower()
    }

    fun applyDemonbane(damage: Int) {
        if (this.health >= this.maxHealth * 0.4) {
            return
        }

        val maxDamage = if (isLarge) {
            8.0f
        } else {
            15.0f
        }

        super.hurt(damageSources().magic(), damage.toFloat().coerceAtMost(maxDamage))
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        tag.putInt("InvulnerabilityTicks", this.invulnerabilityTicks)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        this.invulnerabilityTicks = tag.getInt("InvulnerabilityTicks")
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        swing(InteractionHand.MAIN_HAND)
        val flag = entity.hurt(damageSources().mobAttack(this), (this.random.nextInt(15) + 7).toFloat())
        if (flag) {
            entity.addDeltaMovement(Vec3(0.0, 0.4, 0.0))
        }
        this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f)
        return flag
    }

    override fun handleEntityEvent(id: Byte) {
        if (id == EntityEvent.STOP_ATTACKING) {
            repeat(20) {
                level().addParticle(
                    ParticleTypes.PORTAL,
                    x + random.nextDouble() * 2 - 1,
                    y + random.nextDouble() * 2,
                    z + random.nextDouble() * 2 - 1,
                    0.0,
                    0.0,
                    0.0
                )
            }
        } else if (id == EntityEvent.TAMING_FAILED) {
            repeat(20) {
                level().addParticle(
                    ColorParticleOption.create(WitcheryParticles.coloredSmoke, 0xFFFFFF),
                    x + random.nextDouble() * 2 - 1,
                    y + random.nextDouble(),
                    z + random.nextDouble() * 2 - 1,
                    0.0,
                    0.0,
                    0.0
                )
            }
        } else {
            super.handleEntityEvent(id)
        }
    }

    override fun getLightLevelDependentMagicValue(): Float {
        return 1.0f
    }

    override fun getAmbientSound(): SoundEvent? {
        return BrewingSounds.ENTITY_LEONARD_AMBIENT.value()
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent {
        return BrewingSounds.ENTITY_LEONARD_HURT.value()
    }

    override fun getDeathSound(): SoundEvent {
        return BrewingSounds.ENTITY_LEONARD_DEATH.value()
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        this.invulnerabilityTicks = 150
        this.health = this.maxHealth / 4.0f

        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    override fun removeWhenFarAway(distanceToClosestPlayer: Double): Boolean {
        return false
    }

    override fun performRangedAttack(targetEntity: LivingEntity, distance: Float) {
        if (this.level().random.nextBoolean()) {
            swing(InteractionHand.MAIN_HAND)
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f)

            val deltaX = targetEntity.x - this.x
            val deltaY = targetEntity.boundingBox.minY + targetEntity.bbHeight / 2.0f - (this.y + this.bbHeight / 2.0f)
            val deltaZ = targetEntity.z - this.z

            val variance = Mth.sqrt(distance) * 0.5f

            if (!this.level().isClientSide) {
                SPELLS.getRandomValue(random).ifPresent { spell ->
                    this.level().levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, this.blockPosition(), 0)
                    val effect = EntitySpellEffect(
                        this.level(),
                        this,
                        Vec3(
                            deltaX + this.random.nextGaussian() * variance,
                            deltaY,
                            deltaZ + this.random.nextGaussian() * variance
                        ),
                        spell,
                        1
                    )
                    effect.setPos(x, y + bbHeight / 2f, z)
                    this.level().addFreshEntity(effect)
                }
            }
        }
    }

    companion object {
        private val IMMUNITY_TOUCH_OF_DEATH_DAMAGE_CAP_RESET_MODIFIER = AttributeModifier(
            WitcheryBrewing.identifier("leonard_immunity_touch_of_death_damage_cap_reset"),
            -1.0,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
        )

        private val LOW_HEALTH_SCALE_MODIFIER = AttributeModifier(
            WitcheryBrewing.identifier("low_health_scale"),
            2.0,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
        )

        private const val MORTAL_COIL_EFFECT_RADIUS = 40.0

        val SPELLS: SimpleWeightedRandomList<ProjectileSpellEffect> =
            SimpleWeightedRandomList.builder<ProjectileSpellEffect>()
                .add(WitcherySpellEffects.rot, 14)
                .add(WitcherySpellEffects.deprive, 2)
                .add(WitcherySpellEffects.repel, 2)
                .add(WitcherySpellEffects.hinder, 2)
                .add(WitcherySpellEffects.cloy, 2)
                .build()
    }
}
