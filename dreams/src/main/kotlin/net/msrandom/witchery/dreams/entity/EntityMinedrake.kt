package net.msrandom.witchery.dreams.entity

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.BlockTags
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.AnimationState
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.dreams.entity.DreamEntities.minedrake

class EntityMinedrake(entityType: EntityType<EntityMinedrake>, level: Level) : TamableAnimal(entityType, level) {
    @JvmField
    val idleAnimationState = AnimationState()

    init {
        this.xpReward = 0
    }

    constructor(world: Level) : this(minedrake, world)

    override fun registerGoals() {
        super.registerGoals()
        this.goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(1, FloatGoal(this))
        this.goalSelector.addGoal(2, MeleeAttackGoal(this, 1.0, false))
        this.goalSelector.addGoal(3, RandomStrollGoal(this, 0.8))
        this.goalSelector.addGoal(4, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        this.goalSelector.addGoal(5, RandomLookAroundGoal(this))
        this.targetSelector.addGoal(1, OwnerHurtTargetGoal(this))
        this.targetSelector.addGoal(2, HurtByTargetGoal(this))
        this.targetSelector.addGoal(3, NonTameRandomTargetGoal(this, Player::class.java, true, null))
    }

    override fun getMaxFallDistance(): Int {
        return if (this.target == null) {
            3
        } else {
            this.health.toInt() + 2
        }
    }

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

    override fun getHurtSound(damageSource: DamageSource): SoundEvent = SoundEvents.GHAST_SCREAM
    override fun getDeathSound(): SoundEvent = SoundEvents.GHAST_DEATH

    override fun doHurtTarget(entity: Entity): Boolean {
        if (!this.level().isClientSide) {
            this.level().explode(this, x, y, z, 1.5f, Level.ExplosionInteraction.MOB)
            this.remove(RemovalReason.KILLED)
            val position = BlockPos.containing(x, boundingBox.minY - 1.0, z)
            val state = level().getBlockState(position)
            if (state.`is`(BlockTags.DIRT)) {
                level().setBlock(
                    position,
                    if (random.nextBoolean()) Blocks.POPPY.defaultBlockState() else Blocks.DANDELION.defaultBlockState(),
                    Block.UPDATE_ALL
                )
            }
        }
        return true
    }

    override fun die(source: DamageSource) {
        super.die(source)
        if (!this.level().isClientSide) {
            this.level().explode(this, x, y, z, 1.0f, Level.ExplosionInteraction.NONE)
        }
    }

    override fun isFood(stack: ItemStack) = false
    override fun getBreedOffspring(level: ServerLevel, otherParent: AgeableMob) = null
}
