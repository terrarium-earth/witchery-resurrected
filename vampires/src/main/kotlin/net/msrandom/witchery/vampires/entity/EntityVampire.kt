package net.msrandom.witchery.vampires.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.rangeTo
import net.msrandom.witchery.vampires.block.BlockBloodCrucible
import net.msrandom.witchery.vampires.block.VampireBlocks.bloodCrucible
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.vampires.item.VampireItems
import net.msrandom.witchery.vampires.traits.checkForVampireDeath
import net.msrandom.witchery.vampires.traits.isInSunlight
import kotlin.jvm.optionals.getOrNull
import kotlin.streams.asSequence

// TODO (release) move to brains API, schedule so at night they steal blood
class EntityVampire(entityType: EntityType<EntityVampire>, world: Level) : PathfinderMob(entityType, world) {
    private var damageDone = 0f
    private var village: SectionPos? = null
    private var basePosition: BlockPos? = null

    init {
        (getNavigation() as GroundPathNavigation).setCanOpenDoors(true)
        xpReward = 20
    }

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        goalSelector.addGoal(1, FloatGoal(this))
        goalSelector.addGoal(2, RestrictSunGoal(this))
        goalSelector.addGoal(3, FleeSunGoal(this, 1.0))
        goalSelector.addGoal(8, MeleeAttackGoal(this, 1.0, false))
        goalSelector.addGoal(9, OpenDoorGoal(this, true))
        goalSelector.addGoal(10, RandomStrollGoal(this, 1.0))
        goalSelector.addGoal(11, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(12, RandomLookAroundGoal(this))
        targetSelector.addGoal(1, HurtByTargetGoal(this))

        targetSelector.addGoal(
            2,
            NearestAttackableTargetGoal(
                this,
                PathfinderMob::class.java,
                0,
                false,
                true,
            ) { entity -> entity is Villager && village != null && entity.isSleeping }
        )
    }

    private fun teleportHome(pos: BlockPos) {
        var pos = pos
        val top = level().maxBuildHeight - 6
        val bottom = level().minBuildHeight + 3

        for (distance in 1..16) {
            if (pos.y !in bottom..top) {
                return
            }

            val state = level().getBlockState(pos)
            if (state.blocksMotion() && state.isSolidRender(level(), pos) && level().isAir(pos.above()) && level().isAir(pos.above(2))) {
                teleportTo(pos.x + 0.5, pos.y + 1.05, pos.z + 0.5)
                return
            }

            if (distance % 2 == 0) {
                pos = pos.below(distance)
            } else {
                pos = pos.above(distance)
            }

        }
    }

    override fun customServerAiStep() {
        super.customServerAiStep()
        if (!level().isClientSide) {
            if (level().isDay) {
                if (lastHurtByMob == null) {
                    target = null
                }

                if (tickCount % 100 == 2) {
                    village = null
                    damageDone = 0.0f

                    basePosition?.let {
                        if (it.distToCenterSqr(position()) > 16.0) {
                            playSound(TransformationSounds.ENTITY_VAMPIRE_POOF, 0.5f, randomPitch)
                            level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                            teleportHome(it)

                            playSound(TransformationSounds.ENTITY_VAMPIRE_POOF, 0.5f, randomPitch)
                            level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                            restrictTo(it, 4)
                        }
                    }
                }

                if (tickCount % 20 == 2 && isInSunlight()) {
                    igniteForSeconds(2f)
                }
            } else if (damageDone >= 20.0f) {
                if (village != null) {
                    target = null
                    lastHurtByMob = null
                    village = null
                    basePosition?.let {
                        playSound(TransformationSounds.ENTITY_VAMPIRE_POOF, 0.5f, randomPitch)
                        level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                        teleportHome(it)

                        playSound(TransformationSounds.ENTITY_VAMPIRE_POOF, 0.5f, randomPitch)
                        level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                        restrictTo(it, 4)

                        tryFillBloodCrucible()
                    }
                }
            } else if (village == null && tickCount % 500 == 2) {
                val sectionPos = SectionPos.of(this)

                // 128?
                val villageSection = SectionPos.cube(sectionPos, 8).asSequence().filter {
                    (level() as ServerLevel).sectionsToVillage(it) == 0
                }.minByOrNull {
                    it.distSqr(sectionPos)
                }

                village = villageSection

                if (villageSection != null) {
                    val townPos = villageSection.center()
                    playSound(TransformationSounds.ENTITY_VAMPIRE_POOF, 0.5f, randomPitch)
                    level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                    teleportHome(townPos)
                    playSound(TransformationSounds.ENTITY_VAMPIRE_POOF, 0.5f, randomPitch)
                    level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                    restrictTo(townPos, 24)
                }
            }
        }
    }

    override fun handleEntityEvent(id: Byte) {
        if (id == EntityEvent.STOP_ATTACKING) {
            repeat(20) {
                level().addParticle(
                    ParticleTypes.SMOKE,
                    x + random.nextDouble() * 1.6 - 0.8,
                    y + random.nextDouble() * 1.5,
                    z + random.nextDouble() * 1.6 - 0.8,
                    0.0,
                    0.0,
                    0.0
                )
            }
        } else {
            super.handleEntityEvent(id)
        }
    }

    private fun tryFillBloodCrucible() {
        basePosition?.let {
            for (pos in it.offset(-6, -6, -6).rangeTo(it.offset(6, 6, 6))) {
                val state = level().getBlockState(pos)
                if (state.block === bloodCrucible) {
                    if (state.getValue(BlockBloodCrucible.BLOOD) < 3) {
                        level().setBlock(pos, state.cycle(BlockBloodCrucible.BLOOD), Block.UPDATE_ALL)
                    }
                    return
                }
            }
        }
    }

    override fun getSwimSound(): SoundEvent = SoundEvents.HOSTILE_SWIM
    override fun getSwimSplashSound(): SoundEvent = SoundEvents.HOSTILE_SPLASH

    override fun getAmbientSound(): SoundEvent? = SoundEvents.VILLAGER_AMBIENT
    override fun getHurtSound(damageSource: DamageSource): SoundEvent? = SoundEvents.VILLAGER_HURT
    override fun getDeathSound(): SoundEvent? = SoundEvents.VILLAGER_DEATH
    override fun getVoicePitch() = 0.6f

    override fun aiStep() {
        updateSwingTime()
        val f = this.lightLevelDependentMagicValue
        if (f > 0.5f) {
            noActionTime += 2
        }
        super.aiStep()
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        if (entity !is Villager) {
            return super.doHurtTarget(entity)
        }

        val bloodContainer = entity.getCapability(BloodContainer.CAPABILITY) ?: return super.doHurtTarget(entity)

        if (random.nextInt(10) != 0) {
            return true
        }

        val taken = bloodContainer.take(30, this)

        if (taken > 0) {
            val health = 30 / 7.5f

            damageDone += health

            heal(health)

            level().playSound(
                null,
                entity.x,
                entity.y + entity.bbHeight * 0.8,
                entity.z,
                TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK,
                soundSource,
                0.5f,
                randomPitch,
            )

            level().addNewParticles(
                DustParticleOptions.REDSTONE,
                entity.x,
                entity.y + entity.bbHeight * 0.8,
                entity.z,
                xOffset = 0.5,
                yOffset = 0.2
            )
        }

        return true
    }

    override fun playStepSound(pos: BlockPos, state: BlockState) {}

    override fun rideTick() {
        super.rideTick()

        val vehicle = vehicle
        if (vehicle is PathfinderMob) {
            yBodyRot = vehicle.yBodyRot
        }
    }

    override fun getFallSounds() = Fallsounds(SoundEvents.HOSTILE_SMALL_FALL, SoundEvents.HOSTILE_BIG_FALL)

    override fun die(source: DamageSource) {
        if (checkForVampireDeath(this, source)) {
            return
        }
        super.die(source)
    }

    // TODO Datagen
    //  override fun getDropItem(): Item? = Items.SHEARS

    override fun removeWhenFarAway(distanceToClosestPlayer: Double) = false

    private fun addRandomArmor() {
        val male = random.nextBoolean()
        if (male) {
            setItemSlot(
                EquipmentSlot.FEET,
                ItemStack(if (random.nextInt(4) == 0) VampireItems.vampireHeels else VampireItems.vampireShoes)
            )
            setItemSlot(
                EquipmentSlot.LEGS,
                ItemStack(if (random.nextInt(3) == 0) VampireItems.vampireSkirt else VampireItems.vampirePants)
            )
            setItemSlot(
                EquipmentSlot.CHEST,
                ItemStack(if (random.nextInt(3) == 0) VampireItems.vampireChestplate else VampireItems.vampireWaistCoat)
            )
        } else {
            setItemSlot(
                EquipmentSlot.FEET,
                ItemStack(if (random.nextInt(3) == 0) VampireItems.vampireShoes else VampireItems.vampireHeels)
            )
            setItemSlot(
                EquipmentSlot.LEGS,
                ItemStack(if (random.nextInt(4) == 0) VampireItems.vampirePants else VampireItems.vampireSkirt)
            )
            setItemSlot(
                EquipmentSlot.CHEST,
                ItemStack(if (random.nextInt(3) == 0) VampireItems.vampireChestplate else VampireItems.vampireCorset)
            )
        }
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        addRandomArmor()
        basePosition = blockPosition()
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        if (tag.contains("Base")) {
            basePosition = NbtUtils.readBlockPos(tag, "Base").getOrNull()
        }
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        basePosition?.let {
            tag.put("Base", NbtUtils.writeBlockPos(it))
        }
    }

    override fun getPassengerRidingPosition(entity: Entity): Vec3 =
        super.getPassengerRidingPosition(entity).add(0.0, -0.5, -0.0)
}
