package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.item.ItemStack
import net.minecraft.core.Direction
import net.minecraft.sounds.SoundSource
import net.minecraft.core.BlockPos
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.checkPermissions
import net.neoforged.neoforge.common.Tags

class TillingBrewEffect : BrewEffect(0) {
    override fun affectBlock(
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        duration: Int,
        stack: ItemStack
    ) {
        var stage = 0

        filled(radius + amplifier - 1) { x, y ->
            for (i in -1..1) {
                val point = position.offset(x, i, y)
                val state = world.getBlockState(point)
                val block = state.block

                if ((!state.`is`(BlockTags.DIRT) &&
                        (!state.`is`(BlockTags.SAND) || amplifier <= 0) &&
                        (!state.`is`(Tags.Blocks.NETHERRACKS) || amplifier <= 1) &&
                        (!state.`is`(BlockTags.SOUL_FIRE_BASE_BLOCKS) || amplifier <= 2)
                    ) ||
                    !world.isAir(point.above()) ||
                    !world.checkPermissions(permissionEntity, point, playerThrown)
                ) {
                    continue
                }

                world.setBlock(point, Blocks.FARMLAND.defaultBlockState(), Block.UPDATE_ALL)

                if (world.random.nextInt(++stage) != 0) {
                    continue
                }

                val stepSound = block.getSoundType(state, world, point, null)
                world.playSound(
                    thrower as? Player,
                    (point.x + 0.5f).toDouble(),
                    (point.y + 0.5f).toDouble(),
                    (point.z + 0.5f).toDouble(),
                    stepSound.stepSound,
                    SoundSource.BLOCKS,
                    (stepSound.getVolume() + 1.0f) / 2.0f,
                    stepSound.getPitch() * 0.8f,
                )
            }
        }
    }
}
