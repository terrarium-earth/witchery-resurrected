package net.msrandom.witchery.block.wood

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.RotatedPillarBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.entity.EntityEnt
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.randomPitch

class WitcheryBlockLog(private val woodType: WitcheryWoodType, properties: Properties) : RotatedPillarBlock(properties) {
    override fun getFlammability(state: BlockState, level: BlockGetter, pos: BlockPos, direction: Direction) =
        woodType.plankFlammability

    override fun getFireSpreadSpeed(state: BlockState, level: BlockGetter, pos: BlockPos, direction: Direction) =
        woodType.plankFlammability

    override fun playerDestroy(level: Level, player: Player, pos: BlockPos, state: BlockState, blockEntity: BlockEntity?, stack: ItemStack) {
        if (level.isClientSide) {
            super.playerDestroy(level, player, pos, state, blockEntity, stack)
            return
        }

        var chance = 0.01
        for (facing in Direction.entries) {
            if (level.getBlockState(pos.relative(facing)).`is`(this)) {
                chance += 0.01
            }
        }

        chance = chance.coerceAtMost(0.05)

        val roll = level.random.nextDouble()
        if (roll >= chance) {
            super.playerDestroy(level, player, pos, state, blockEntity, stack)
            return
        }

        val maxDistance = 16
        val minDistance = 8

        var dx = level.random.nextInt(minDistance * 2 + 1)
        if (dx > minDistance) {
            dx += maxDistance
        }

        var dz = level.random.nextInt(minDistance * 2 + 1)
        if (dz > minDistance) {
            dz += maxDistance
        }

        var entPosition = pos.offset(-maxDistance + dx, 0, -maxDistance + dz)

        while (!level.isAir(entPosition) && entPosition.y < pos.y + 8) {
            entPosition = entPosition.above()
        }

        while (level.isAir(entPosition) && entPosition.y > 0) {
            entPosition = entPosition.below()
        }

        var freeSpace = 0
        while (level.isAir(entPosition.above(freeSpace + 1)) && freeSpace < 6) {
            ++freeSpace
        }

        if (freeSpace < 3) {
            super.playerDestroy(level, player, pos, state, blockEntity, stack)
            return
        }

        val ent = EntityEnt(level, woodType)

        ent.moveTo(entPosition.x + 0.5, entPosition.y + 1.005, entPosition.z + 0.5, 0.0f, 0.0f)
        level.addFreshEntity(ent)
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HARP.value(), ent.soundSource, 0.5f, level.randomPitch)

        level.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5)

        level.playSound(
            null,
            entPosition,
            SoundEvents.SKELETON_HORSE_DEATH,
            ent.soundSource,
            0.5f,
            level.randomPitch
        )

        level.addNewParticles(
            ParticleTypes.LARGE_SMOKE,
            entPosition.x + 0.5,
            entPosition.y.toDouble(),
            entPosition.z + 0.5,
            0.0,
            40,
            2.0,
            4.0,
        )

        super.playerDestroy(level, player, pos, state, blockEntity, stack)
    }
}
