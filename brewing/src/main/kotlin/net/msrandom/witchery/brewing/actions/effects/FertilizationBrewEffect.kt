package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BoneMealItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BonemealableBlock
import net.msrandom.witchery.util.CircleUtils

class FertilizationBrewEffect : BrewEffect(0) {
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
        CircleUtils.filled(radius + amplifier - 1) { x, y ->
            for (i in -1..1) {
                val plantPosition = position.offset(x, i, y)
                val block = world.getBlockState(plantPosition).block
                if (block is BonemealableBlock) {
                    repeat(amplifier + 1) {
                        BoneMealItem.applyBonemeal(ItemStack(Items.BONE_MEAL), world, plantPosition, thrower as? Player)
                    }
                    break
                }
            }
        }
    }
}
