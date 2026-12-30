package net.msrandom.witchery.mutations.entity

import com.mojang.serialization.Dynamic
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.entity.familiar.isFamiliar
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.mutations.entity.ai.NewtAi
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.setValue

class Newt(entityType: EntityType<out Newt>, level: Level) : TamableAnimal(entityType, level) {
    companion object {
        private val EYE_COLOR = SynchedEntityData.defineId(Newt::class.java, EntityDataSerializers.BYTE)
    }

    @JvmField
    val idleAnimationState = AnimationState()

    var eyeColor: DyeColor
        get() = DyeColor.byId(entityData[EYE_COLOR].toInt())
        private set(value) {
            entityData[EYE_COLOR] = value.id.toByte()
        }

    constructor(level: Level) : this(MutationEntities.newt, level)

    override fun registerGoals() {
        super.registerGoals()

        goalSelector.addGoal(1, FloatGoal(this))
        goalSelector.addGoal(2, SitWhenOrderedToGoal(this))
        goalSelector.addGoal(4, TemptGoal(this, 1.25, ::isHealingItem, false))
        goalSelector.addGoal(5, RandomStrollGoal(this, 1.0))
        goalSelector.addGoal(6, BreedGoal(this, 1.0))
        goalSelector.addGoal(9, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(9, RandomLookAroundGoal(this))
    }

    @Suppress("UNCHECKED_CAST")
    override fun getBrain() = super.getBrain() as Brain<Newt>

    override fun brainProvider(): Brain.Provider<Newt> =
        Brain.provider(NewtAi.MEMORY_TYPES, NewtAi.sensorTypes())

    override fun makeBrain(dynamic: Dynamic<*>) =
        NewtAi.makeBrain(brainProvider().makeBrain(dynamic))

    override fun getAmbientSoundInterval() = super.getAmbientSoundInterval() * 2
    override fun checkFallDamage(y: Double, onGround: Boolean, state: BlockState, pos: BlockPos) {}

    override fun customServerAiStep() {
        super.customServerAiStep()
        getBrain().tick(level() as ServerLevel, this)
        NewtAi.updateActivity(this)
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(EYE_COLOR, random.nextInt(16).toByte())
    }

    override fun playStepSound(pos: BlockPos, state: BlockState) = playSound(SoundEvents.SLIME_JUMP_SMALL, 0.15f, 1.0f)

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        compound.putByte("EyeColor", eyeColor.id.toByte())
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        eyeColor = DyeColor.byId(compound.getByte("EyeColor").toInt())
    }

    override fun getSoundVolume(): Float = 0.4f

    override fun tick() {
        super.tick()

        if (level().isClientSide()) {
            if (walkAnimation.speed() < 0.01f) {
                idleAnimationState.startIfStopped(tickCount)
            } else {
                idleAnimationState.stop()
            }
        }
    }

    override fun getEyeY() = position().y + bbHeight * 0.8
    override fun getMaxHeadXRot(): Int = if (isInSittingPose) 20 else super.getMaxHeadXRot()

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        val stack = player.getItemInHand(hand)
        if (isTame) {
            if (!stack.isEmpty) {
                if (isHealingItem(stack) && health < maxHealth) {
                    stack.consume(1, player)
                    heal(10.0f)
                    return InteractionResult.sidedSuccess(level().isClientSide)
                }

                DyeColor.getColor(stack)?.let {
                    stack.consume(1, player)
                    eyeColor = it
                    return InteractionResult.sidedSuccess(level().isClientSide)
                }

                if (stack.item === Items.NAME_TAG || stack.item === WitcheryGeneralItems.polynesiaCharm || stack.item === WitcheryGeneralItems.devilTongueCharm) {
                    return InteractionResult.PASS
                }
            }
            if (isOwnedBy(player) && !isFood(stack) && !isHealingItem(stack)) {
                if (!level().isClientSide) {
                    isOrderedToSit = !isOrderedToSit
                    jumpControl.jump()
                    jumping = false
                    getNavigation().stop()
                    target = null
                }
                return InteractionResult.sidedSuccess(level().isClientSide)
            }
        } else if (!stack.isEmpty && isFood(stack)) {
            stack.consume(1, player)
            if (!level().isClientSide) {
                if (random.nextInt(3) == 0) {
                    setPersistenceRequired()
                    getNavigation().stop()
                    target = null
                    isOrderedToSit = true
                    tame(player)
                    navigation.stop()
                    level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED)
                } else {
                    level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide)
        }
        return super.mobInteract(player, hand)
    }

    private fun isHealingItem(stack: ItemStack) = stack.`is`(NewtAi.NEWT_HEALING_ITEM)
    override fun isFood(stack: ItemStack) = stack.`is`(NewtAi.NEWT_BREEDING_ITEM)

    override fun canMate(animal: Animal) =
        animal !== this && isTame && animal is Newt && animal.isTame && !animal.isInSittingPose && isInLove && animal.isInLove

    override fun removeWhenFarAway(distanceToClosestPlayer: Double) = false

    override fun getBreedOffspring(serverLevel: ServerLevel, mate: AgeableMob): AgeableMob {
        val entity = Newt(serverLevel)
        if (ownerUUID != null) {
            entity.setPersistenceRequired()
            entity.eyeColor = eyeColor
        }
        return entity
    }
}
