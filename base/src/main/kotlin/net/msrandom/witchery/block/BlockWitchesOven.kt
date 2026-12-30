package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.AbstractFurnaceBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.msrandom.witchery.init.WitcheryTileEntities

class BlockWitchesOven(properties: Properties) : AbstractFurnaceBlock(properties) {
    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>,
    ) = createFurnaceTicker(level, blockEntityType, WitcheryTileEntities.WITCHES_OVEN)

    override fun codec(): MapCodec<BlockWitchesOven> = simpleCodec(::BlockWitchesOven)

    override fun openContainer(level: Level, pos: BlockPos, player: Player) {
        val entity = WitcheryTileEntities.WITCHES_OVEN.getBlockEntity(level, pos)

        if (entity != null) {
            player.openMenu(entity)
        }
    }

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        if (!state.getValue(BlockStateProperties.LIT)) {
            return
        }

        val direction = state.getValue(FACING)
        val x = pos.x + 0.5
        val y = pos.y + random.nextDouble() * 0.375 + 0.25
        val z = pos.z + 0.5
        val sameAxisOffset = 0.52
        val differentAxisOffset = random.nextDouble() * 0.6 - 0.3

        when (direction) {
            Direction.WEST -> {
                level.addParticle(ParticleTypes.SMOKE, x - sameAxisOffset, y, z + differentAxisOffset, 0.0, 0.0, 0.0)
                level.addParticle(ParticleTypes.FLAME, x - sameAxisOffset, y, z + differentAxisOffset, 0.0, 0.0, 0.0)
            }

            Direction.EAST -> {
                level.addParticle(ParticleTypes.SMOKE, x + sameAxisOffset, y, z + differentAxisOffset, 0.0, 0.0, 0.0)
                level.addParticle(ParticleTypes.FLAME, x + sameAxisOffset, y, z + differentAxisOffset, 0.0, 0.0, 0.0)
            }

            Direction.NORTH -> {
                level.addParticle(ParticleTypes.SMOKE, x + differentAxisOffset, y, z - sameAxisOffset, 0.0, 0.0, 0.0)
                level.addParticle(ParticleTypes.FLAME, x + differentAxisOffset, y, z - sameAxisOffset, 0.0, 0.0, 0.0)
            }

            Direction.SOUTH -> {
                level.addParticle(ParticleTypes.SMOKE, x + differentAxisOffset, y, z + sameAxisOffset, 0.0, 0.0, 0.0)
                level.addParticle(ParticleTypes.FLAME, x + differentAxisOffset, y, z + sameAxisOffset, 0.0, 0.0, 0.0)
            }

            else -> {}
        }
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) =
        WitcheryTileEntities.WITCHES_OVEN.create(pos, state)
}
