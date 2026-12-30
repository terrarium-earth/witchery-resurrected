package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageSources
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

class BlockWildBramble(properties: Properties) : BlockBramble(properties) {
    override fun playerDestroy(world: Level, player: Player, pos: BlockPos, state: BlockState, blockEntity: BlockEntity?, stack: ItemStack) {
        super.playerDestroy(world, player, pos, state, blockEntity, stack)
        if (!world.isClientSide && stack.item != Items.GOLDEN_AXE) {
            spreadToIfEmpty(world, pos.east())
            spreadToIfEmpty(world, pos.south())
            spreadToIfEmpty(world, pos.west())
            spreadToIfEmpty(world, pos.north())
            spreadToIfEmpty(world, pos.offset(1, 0, 1))
            spreadToIfEmpty(world, pos.offset(-1, 0, -1))
            spreadToIfEmpty(world, pos.offset(-1, 0, 1))
            spreadToIfEmpty(world, pos.offset(1, 0, -1))
        }
    }

    private fun spreadToIfEmpty(world: Level, pos: BlockPos) {
        if (!world.isClientSide) {
            var y = pos.below()
            while (y.y <= pos.y + 1) {
                val block = world.getBlockState(y).block
                if (block === Blocks.SNOW || block === Blocks.SHORT_GRASS || block === Blocks.AIR) {
                    val belowBlock = world.getBlockState(y.below()).block
                    if (belowBlock !== Blocks.AIR && world.random.nextBoolean()) {
                        world.setBlock(y, defaultBlockState(), 3)
                        if (world.random.nextInt(3) != 0) {
                            break
                        }
                    }
                }
                y = y.above()
            }
        }
    }

    override fun entityInside(state: BlockState, world: Level, pos: BlockPos, entity: Entity) {
        entity.hurt(world.damageSources().cactus(), 1.0f)
    }
}
