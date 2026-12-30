package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.canReplace

class FlowersBrewEffect : BrewEffect(0x0) {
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
        stack: ItemStack,
    ) {
        filled(radius + amplifier - 1) { x: Int, y: Int ->
            for (h in -1..1) {
                val point = position.offset(x, h, y)
                if (canReplace(world, point, permissionEntity, playerThrown) &&
                    world.getFluidState(point).isEmpty &&
                    world.getBlockState(point).canSurvive(world, point) &&
                    world.random.nextInt((8 - amplifier).coerceAtLeast(1)) == 0
                ) {
                    // TODO Tag
                    val flowers = listOf(
                        Blocks.DANDELION,
                        Blocks.POPPY,
                        Blocks.BLUE_ORCHID,
                        Blocks.ALLIUM,
                        Blocks.AZURE_BLUET,
                        Blocks.RED_TULIP,
                        Blocks.ORANGE_TULIP,
                        Blocks.WHITE_TULIP,
                        Blocks.PINK_TULIP,
                        Blocks.OXEYE_DAISY,
                    )

                    val flower = flowers[world.random.nextInt(flowers.size)]

                    world.setBlockAndUpdate(point, flower.defaultBlockState())
                }
            }
        }
    }
}
