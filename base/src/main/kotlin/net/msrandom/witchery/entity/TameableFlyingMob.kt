package net.msrandom.witchery.entity

import com.mojang.datafixers.util.Either
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.control.FlyingMoveControl
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.animal.FlyingAnimal
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.util.*
import kotlin.math.abs

abstract class TameableFlyingMob(entityType: EntityType<out TameableFlyingMob>, level: Level) : TamableAnimal(entityType, level), FlyingAnimal {
    init {
        moveControl = FlyingMoveControl(this, 10, false)
    }

    override fun createNavigation(level: Level): PathNavigation = FlyingPathNavigation(this, level)

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader): Float {
        val belowState = level.getBlockState(pos.below())
        val isLand = belowState.`is`(Blocks.GRASS_BLOCK) || belowState.`is`(BlockTags.LEAVES)

        return if (isLand) {
            10.0f
        } else {
            0f
        }
    }

    protected fun unableToFollowTarget(target: Either<EntityBinding, GlobalPos>): Boolean {
        return target.map(::unableToFollowEntity) {
            if (it.dimension != level().dimension()) {
                playSound(WitcherySounds.GENERIC_FAILURE.value(), 0.5f, this.randomPitch)
                level().addNewParticles(ParticleTypes.SMOKE, x, y, z)
                true
            } else {
                false
            }
        }
    }

    protected fun unableToFollowEntity(binding: EntityBinding): Boolean {
        val boundEntity = binding.boundEntity(level())

        if (boundEntity == null) {
            playSound(WitcherySounds.GENERIC_FAILURE.value(), 0.5f, this.randomPitch)
            level().addNewParticles(ParticleTypes.SMOKE, x, y, z)
            return true
        }

        return false
    }

    fun getItemTarget(item: ItemStack): Either<EntityBinding, GlobalPos>? {
        val locationBinding = item.get(WitcheryComponents.locationBinding)

        if (locationBinding != null) {
            return Either.right(locationBinding)
        }

        val entityBinding = item.get(WitcheryComponents.entityBinding)

        if (entityBinding != null) {
            return Either.left(entityBinding)
        }

        return null
    }

    protected fun Either<EntityBinding, GlobalPos>.getBindingIfInlevel(): PositionBinding? {
        return this.map(
            { it.boundEntity(level())?.takeIf { entity -> entity.level() == level() }?.let(PositionBinding::Entity) },
            { it.takeIf { pos -> pos.dimension == level().dimension() }?.let(PositionBinding::Position) }
        )
    }

    override fun checkFallDamage(y: Double, onGround: Boolean, state: BlockState, pos: BlockPos) {
    }

    override fun travel(travelVector: Vec3) {
        if (!isControlledByLocalInstance) {
            calculateEntityAnimation(false)
            return
        }

        if (isInWater) {
            moveRelative(0.02f, travelVector)
            move(MoverType.SELF, deltaMovement)
            deltaMovement * 0.8
        } else if (isInLava) {
            moveRelative(0.02f, travelVector)
            move(MoverType.SELF, deltaMovement)
            deltaMovement *= 0.5
        } else {
            val ground = blockPosBelowThatAffectsMyMovement

            var f = 0.91f
            if (onGround()) {
                f = level().getBlockState(ground).getFriction(level(), ground, this) * 0.91f
            }

            val accelerationScale = 0.16277137f / (f * f * f)
            f = 0.91f
            if (onGround()) {
                f = level().getBlockState(ground).getFriction(level(), ground, this) * 0.91f
            }

            if (onGround()) {
                moveRelative(accelerationScale * 0.1f, travelVector);
            } else {
                moveRelative(speed, travelVector);
            }

            move(MoverType.SELF, deltaMovement)
            deltaMovement *= f.toDouble()
        }

        calculateEntityAnimation(false)
    }

    override fun onClimbable() = false

    override fun isFlying(): Boolean {
        if (abs(deltaMovement.y()) >= 0.01) {
            return true
        }

        val a = BlockPos.containing(boundingBox.minX, y - 0.0625, boundingBox.minZ)
        val b = BlockPos.containing(boundingBox.maxX, y - 0.0625, boundingBox.minZ)
        val c = BlockPos.containing(boundingBox.minX, y - 0.0625, boundingBox.maxZ)
        val d = BlockPos.containing(boundingBox.maxX, y - 0.0625, boundingBox.maxZ)

        for (pos in arrayOf(a, b, c, d)) {
            val supportingBlock = level().getBlockState(pos)

            if (supportingBlock.isSolid || supportingBlock.`is`(BlockTags.LEAVES)) {
                return false
            }
        }

        return true
    }

    override fun canFlyToOwner() = true
}
