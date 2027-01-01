package net.msrandom.witchery.villages.entity

import net.msrandom.witchery.villages.WitcheryVillages
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.core.component.DataComponents
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.tags.StructureTags
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.monster.Creeper
import net.minecraft.world.entity.monster.CrossbowAttackMob
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.monster.Vindicator
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.*
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.villages.world.VillageBrandingProcessor
import net.neoforged.neoforge.common.CommonHooks
import kotlin.jvm.optionals.getOrNull
import kotlin.streams.asSequence

// TODO (release) idk what the max possible reputation is
const val MAX_REP = 100

class EntityVillageGuard(type: EntityType<out EntityVillageGuard>, world: Level) : PathfinderMob(type, world),
    CrossbowAttackMob/*, BloodContainingEntity*/ {
    constructor(world: Level) : this(WitcheryVillages.villageGuard, world)

    private var aiArrowAttack: RangedCrossbowAttackGoal<EntityVillageGuard>? = null
    private var aiAttackOnCollide: NearestAttackableTargetGoal<Player>? = null

    private var homeCheckTimer = 0

    val isChargingCrossbow: Boolean by IS_CHARGING_CROSSBOW

    init {
        (getNavigation() as GroundPathNavigation).setCanOpenDoors(true)
        xpReward = 5
    }

    override fun registerGoals() {
        super.registerGoals()
        aiArrowAttack = object : RangedCrossbowAttackGoal<EntityVillageGuard>(this, 1.0, 15f) {
            override fun start() {
                super.start()
                isAggressive = true
            }

            override fun stop() {
                super.stop()
                isAggressive = false
            }
        }

        aiAttackOnCollide = NearestAttackableTargetGoal(this, Player::class.java, false)
        goalSelector.addGoal(1, FloatGoal(this))
        // TODO Should this use the golem version (GolemRandomStrollInVillageGoal)?
        goalSelector.addGoal(6, MoveThroughVillageGoal(this, 0.6, false, 4) { true })
        goalSelector.addGoal(7, MoveTowardsRestrictionGoal(this, 1.0))
        goalSelector.addGoal(8, OpenDoorGoal(this, true))
        goalSelector.addGoal(10, WaterAvoidingRandomStrollGoal(this, 1.0))
        goalSelector.addGoal(11, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(12, RandomLookAroundGoal(this))

        targetSelector.addGoal(1, DefendVillageTargetGoal(this))
        targetSelector.addGoal(2, HurtByTargetGoal(this).setAlertOthers())

        targetSelector.addGoal(
            3,
            NearestAttackableTargetGoal(
                this,
                LivingEntity::class.java,
                0,
                false,
                true,
            ) {
                if (it is Vindicator) {
                    return@NearestAttackableTargetGoal !it.mainHandItem.isEmpty
                }

                // TODO (hunters, goblins)
                if (it is Enemy/* && it !is EntityWitchHunter || it is entity.EntityGoblin*/) {
                    return@NearestAttackableTargetGoal it !is Creeper
                }

                if (it !is Player) {
                    return@NearestAttackableTargetGoal false
                }

                val target = it.lastHurtByMob
                if (target !is Player) {
                    return@NearestAttackableTargetGoal false
                }

                val bounds = boundingBox.inflate(10.0, 8.0, 10.0)
                val villagers = level().getNearbyEntities(Villager::class.java, TargetingConditions.forCombat().range(64.0), this, bounds)

                val rep = villagers.minOfOrNull {
                    it.getPlayerReputation(target)
                }

                rep != null && rep >= MAX_REP
            }
        )

        if (!level().isClientSide) {
            setCombatTask()
        }
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(IS_CHARGING_CROSSBOW, false)
        builder.define(HAS_TARGET, false)
    }

    override fun handleEntityEvent(id: Byte) {
        if (id != CONVERTED) {
            super.handleEntityEvent(id)
            return
        }

        repeat(20) {
            level().addParticle(
                ParticleTypes.INSTANT_EFFECT,
                x + random.nextDouble() * 1.2 - 0.6,
                y + random.nextDouble() * 1.8,
                z + random.nextDouble() * 1.2 - 0.6,
                0.0,
                0.0,
                0.0,
            )
        }
    }

    override fun customServerAiStep() {
        if (--homeCheckTimer <= 0) {
            homeCheckTimer = random.nextInt(50) + 70

            val sectionPos = SectionPos.of(this)

            val level = level() as ServerLevel

            val villageSection = SectionPos.cube(sectionPos, 2).asSequence().filter {
                level.sectionsToVillage(it) == 0
            }.minByOrNull {
                it.distSqr(sectionPos)
            }

            if (villageSection == null) {
                clearRestriction()
            } else {
                val distance = level.sectionsToVillage(sectionPos)

                // TODO Not entirely accurate
                val radius = if (distance > 0) {
                    sectionPos.distManhattan(villageSection) * 16
                } else {
                    48
                }

                val x = SectionPos.sectionToBlockCoord(villageSection.x(), 8)
                val y = villageSection.minBlockY()
                val z = SectionPos.sectionToBlockCoord(villageSection.z(), 8)

                val pos = level().getHeightmapPos(Heightmap.Types.WORLD_SURFACE, BlockPos(x, y, z))

                restrictTo(pos, (radius * 1.5f).toInt())
                if (target == null) {
                    heal(1.0f)
                    /*                    if (world.random.nextInt(4) == 0) {
                                            blood = (blood + 1).coerceAtMost(500)
                                        }*/
                }
            }
        }
        super.customServerAiStep()
    }

    override fun getSwimSound(): SoundEvent = SoundEvents.HOSTILE_SWIM
    override fun getSwimSplashSound(): SoundEvent = SoundEvents.HOSTILE_SPLASH

    override fun getAmbientSound(): SoundEvent? = SoundEvents.VILLAGER_AMBIENT
    override fun getHurtSound(damageSource: DamageSource): SoundEvent? = SoundEvents.VILLAGER_HURT
    override fun getDeathSound(): SoundEvent? = SoundEvents.VILLAGER_DEATH
    override fun getVoicePitch() = 0.8f

    override fun aiStep() {
        updateSwingTime()
        val f = this.lightLevelDependentMagicValue
        if (f > 0.5f) {
            noActionTime += 2
        }
        super.aiStep()
    }

    override fun isPassengerOfSameVehicle(entity: Entity): Boolean {
        return entity is EntityVillageGuard
    }

    override fun setTarget(target: LivingEntity?) {
        val currentTarget = getTarget()

        super.setTarget(target)

        val newTarget = getTarget()

        if (currentTarget != newTarget) {
            entityData[HAS_TARGET] = newTarget != null
        }
    }

    fun hasTarget(): Boolean = entityData[HAS_TARGET]

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        if (source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount)
        }

        if (source.isCreativePlayer) {
            return super.hurt(source, amount)
        }

        if (source.entity == null) {
            return super.hurt(source, amount)
        }

        // TODO (hunters)
        if (source.entity !is EntityVillageGuard/* && source.entity !is EntityWitchHunter*/) {
            return super.hurt(source, amount)
        }

        return false
    }

    override fun playStepSound(pos: BlockPos, state: BlockState) {}

    override fun rideTick() {
        super.rideTick()
        vehicle.let {
            if (it is PathfinderMob) {
                yBodyRot = it.yBodyRot
            }
        }
    }

    override fun getFallSounds(): Fallsounds {
        return Fallsounds(SoundEvents.HOSTILE_SMALL_FALL, SoundEvents.HOSTILE_BIG_FALL)
    }

    private fun addRandomArmor() {
        val chestplate = if (random.nextInt(5) == 0) {
            Items.IRON_CHESTPLATE
        } else {
            Items.LEATHER_CHESTPLATE
        }

        val helmet = if (random.nextInt(5) == 0) {
            Items.IRON_HELMET
        } else {
            Items.LEATHER_HELMET
        }

        setItemInHand(InteractionHand.MAIN_HAND, ItemStack(Items.CROSSBOW))

        setItemInHand(InteractionHand.OFF_HAND, ItemStack(Items.SHIELD).apply {
            val structures = registryAccess().lookupOrThrow(Registries.STRUCTURE)[StructureTags.VILLAGE].getOrNull()

            if (structures != null) {
                val pattern = VillageBrandingProcessor.optionalPatternLayers(level() as ServerLevel, blockPosition(), structures)

                if (pattern != null) {
                    set(DataComponents.BANNER_PATTERNS, pattern)
                }
            }
        })

        setItemSlot(EquipmentSlot.FEET, ItemStack(Items.LEATHER_BOOTS))
        setItemSlot(EquipmentSlot.LEGS, ItemStack(Items.LEATHER_LEGGINGS))
        setItemSlot(EquipmentSlot.CHEST, ItemStack(chestplate))
        setItemSlot(EquipmentSlot.HEAD, ItemStack(helmet))
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        addRandomArmor()
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    private fun setCombatTask() {
        aiAttackOnCollide?.let(goalSelector::removeGoal)
        aiArrowAttack?.let(goalSelector::removeGoal)
        val stack = this.mainHandItem
        if (!stack.isEmpty && stack.item is CrossbowItem) {
            aiArrowAttack?.let { goalSelector.addGoal(4, it) }
        } else {
            aiAttackOnCollide?.let { goalSelector.addGoal(4, it) }
        }
    }

    override fun performRangedAttack(target: LivingEntity, distanceFactor: Float) {
        /*
       TODO (vampires)
        if (this.isTransfixed) {
            return
        }
         */
        performCrossbowAttack(this, 1.6f)
    }

    override fun performCrossbowAttack(user: LivingEntity, velocity: Float) {
        val hand = ProjectileUtil.getWeaponHoldingHand(user) { item -> item is CrossbowItem }
        val weapon = user.getItemInHand(hand)
        val weaponItem = weapon.item

        if (weaponItem is CrossbowItem) {
            weaponItem.performShooting(
                user.level(),
                user,
                hand,
                weapon,
                velocity,
                1f,
                target,
            )
        }

        this.onCrossbowAttackPerformed()
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        setCombatTask()
    }

    override fun setItemSlot(slot: EquipmentSlot, stack: ItemStack) {
        super.setItemSlot(slot, stack)
        if (!level().isClientSide && slot == EquipmentSlot.MAINHAND) {
            setCombatTask()
        }
    }

    override fun getPassengerRidingPosition(entity: Entity): Vec3 =
        super.getPassengerRidingPosition(entity).subtract(0.0, 0.5, 0.0)

    override fun getProjectile(weapon: ItemStack): ItemStack {
        val weaponItem = weapon.item

        if (weaponItem !is ProjectileWeaponItem) {
            return CommonHooks.getProjectile(this, weapon, ItemStack.EMPTY)
        }

        val predicate = weaponItem.getSupportedHeldProjectiles(weapon)
        val stack = ProjectileWeaponItem.getHeldProjectile(this, predicate)

        return CommonHooks.getProjectile(
            this,
            weapon,
            if (stack.isEmpty) {
                ItemStack(Items.ARROW)
            } else {
                stack
            },
        )
    }

    override fun setChargingCrossbow(chargingCrossbow: Boolean) {
        entityData.set(IS_CHARGING_CROSSBOW, chargingCrossbow)
    }

    override fun onCrossbowAttackPerformed() {
        noActionTime = 0
    }

    companion object {
        private const val CONVERTED = EntityEvent.STOP_ATTACKING

        private val IS_CHARGING_CROSSBOW = SynchedEntityData.defineId(EntityVillageGuard::class.java, EntityDataSerializers.BOOLEAN)
        private val HAS_TARGET = SynchedEntityData.defineId(EntityVillageGuard::class.java, EntityDataSerializers.BOOLEAN)

        fun promote(villager: Villager) {
            val world = villager.level()
            val entity = EntityVillageGuard(world)
            entity.setPersistenceRequired()
            entity.copyPosition(villager)

            entity.finalizeSpawn(
                world as ServerLevelAccessor,
                world.getCurrentDifficultyAt(entity.blockPosition()),
                MobSpawnType.CONVERSION,
                null,
            )

            villager.discard()
            world.addFreshEntity(entity)
            world.broadcastEntityEvent(entity, CONVERTED)
        }
    }
}
