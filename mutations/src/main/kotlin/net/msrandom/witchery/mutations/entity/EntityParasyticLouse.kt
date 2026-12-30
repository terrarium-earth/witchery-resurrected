package net.msrandom.witchery.mutations.entity

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.AnimationState
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import net.minecraft.world.entity.ai.goal.RandomStrollGoal
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.mutations.item.MutationItems.parasyticLouse
import java.util.function.Consumer

class EntityParasyticLouse(entityType: EntityType<EntityParasyticLouse>, level: Level) : Monster(entityType, level) {
    private val effects = mutableListOf<MobEffectInstance>()

    @JvmField
    val idleAnimationState: AnimationState = AnimationState()

    override fun registerGoals() {
        super.registerGoals()
        this.goalSelector.addGoal(1, FloatGoal(this))
        this.goalSelector.addGoal(2, MeleeAttackGoal(this, 1.0, false))
        this.goalSelector.addGoal(3, RandomStrollGoal(this, 1.0, 10))
        this.targetSelector.addGoal(1, HurtByTargetGoal(this).setAlertOthers())

        this.targetSelector.addGoal(
            2,
            NearestAttackableTargetGoal(this, Player::class.java, 0, false, false, null)
        )
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)

        val list = ListTag()

        for (effect in effects) {
            list.add(MobEffectInstance.CODEC.encodeStart<Tag?>(NbtOps.INSTANCE, effect).getOrThrow())
        }

        tag.put("BiteEffects", list)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        effects.clear()

        if (tag.contains("BiteEffects")) {
            val list = tag.getList("BiteEffects", Tag.TAG_COMPOUND.toInt())

            for (effectTag in list) {
                effects.add(MobEffectInstance.CODEC.parse<Tag?>(NbtOps.INSTANCE, effectTag).getOrThrow())
            }
        }
    }

    fun addBiteEffects(effects: Iterable<MobEffectInstance?>) {
        effects.forEach(Consumer { e: MobEffectInstance? -> this.effects.add(e!!) })
    }

    override fun getMovementEmission(): MovementEmission {
        return MovementEmission.EVENTS
    }

    override fun getAmbientSound(): SoundEvent? {
        return SoundEvents.SILVERFISH_AMBIENT
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent {
        return SoundEvents.SILVERFISH_HURT
    }

    override fun getDeathSound(): SoundEvent {
        return SoundEvents.SILVERFISH_DEATH
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        if (entity is LivingEntity && !this.level().isClientSide) {
            for (effect in effects) {
                entity.addEffect(MobEffectInstance(effect))
            }

            effects.clear()
        }

        return super.doHurtTarget(entity)
    }

    override fun playStepSound(pos: BlockPos, state: BlockState) {
        this.playSound(SoundEvents.SILVERFISH_STEP, 0.15f, 1.0f)
    }

    override fun tick() {
        this.yBodyRot = this.yRot
        super.tick()

        if (level().isClientSide()) {
            if (walkAnimation.speed() < 0.01f) {
                idleAnimationState.startIfStopped(tickCount)
            } else {
                idleAnimationState.stop()
            }
        }
    }

    override fun aiStep() {
        super.aiStep()
        if (!this.level().isClientSide && this.target != null && navigation.isDone) {
            this.target = null
        }
    }

    override fun getWalkTargetValue(pos: BlockPos, levelReader: LevelReader): Float {
        return if (levelReader.getBlockState(pos.below()).block === Blocks.STONE) {
            10.0f
        } else {
            super.getWalkTargetValue(pos, levelReader)
        }
    }

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        discard()

        if (hand == InteractionHand.MAIN_HAND) {
            if (!level().isClientSide) {
                val stack = ItemStack(parasyticLouse)
                val item = ItemEntity(this.level(), this.getX(), this.getY() + 0.4, this.getZ(), stack)
                level().addFreshEntity(item)
                return InteractionResult.CONSUME
            }

            return InteractionResult.sidedSuccess(level().isClientSide)
        }

        return super.mobInteract(player, hand)
    }
}
