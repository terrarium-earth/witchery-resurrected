package net.msrandom.witchery.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.item.brews.ItemKettleBrew
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.findSourceOwner

class KettleBrewProjectile : ThrowableItemProjectile {
    var playerInitiated: Boolean = false

    constructor(type: EntityType<out KettleBrewProjectile>, world: Level) : super(type, world)

    constructor(world: Level, entity: LivingEntity, item: ItemStack) : super(
        WitcheryEntities.kettleBrew,
        entity,
        world
    ) {
        this.item = item
    }

    constructor(world: Level, x: Double, y: Double, z: Double, item: ItemStack) : super(
        WitcheryEntities.kettleBrew,
        x,
        y,
        z,
        world
    ) {
        this.item = item
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        compound.putBoolean("PlayerInitiated", playerInitiated)
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        playerInitiated = compound.getBoolean("PlayerInitiated")
    }

    override fun getDefaultGravity() = 0.05

    override fun getDefaultItem(): Item = Items.AIR

    override fun onHit(hitResult: HitResult) {
        if (this.level().isClientSide) {
            return
        }

        val thrower = this.owner

        val pos = when (hitResult) {
            is BlockHitResult -> hitResult.blockPos
            is EntityHitResult -> hitResult.entity.blockPosition()
            else -> blockPosition()
        }

        if (!level().checkPermissions(thrower ?: findSourceOwner(), pos, playerInitiated)) {
            ItemKettleBrew.drop(level(), hitResult, this.item)
            discard()
            return
        }

        val item = item.item

        if (item is ItemKettleBrew && item.impact(level(), this, hitResult)) {
            this.level().levelEvent(LevelEvent.PARTICLES_SPELL_POTION_SPLASH, blockPosition(), 2)
        }

        this.discard()
    }

    fun replaceBlock(world: Level, pos: BlockPos, block: Block) =
        replaceBlock(world, pos, block.defaultBlockState())

    fun replaceBlock(
        level: Level,
        pos: BlockPos,
        state: BlockState,
    ) = replaceBlock(level, pos, state, findSourceOwner(), playerInitiated)

    companion object {
        fun replaceBlock(level: Level, pos: BlockPos, block: Block, actor: Entity? = null, playerInitiated: Boolean) =
            replaceBlock(level, pos, block.defaultBlockState(), actor, playerInitiated)

        fun replaceBlock(level: Level, pos: BlockPos, state: BlockState, actor: Entity? = null, playerInitiated: Boolean): Boolean {
            val original = level.getBlockState(pos)

            if (original.canBeReplaced() && level.checkPermissions(actor, pos, playerInitiated)) {
                level.setBlock(pos, state, 3)
                level.addNewParticles(ParticleTypes.POOF, pos.x + 0.5, pos.y + 0.5, pos.z + 0.5)
                return true
            }

            return false
        }
    }
}
