package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.util.isBlockBreakable

class PruningBrewEffect : BrewEffect(0) {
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
        val r = radius - 1
        for (p in BlockPos.betweenClosed(position.offset(-r, -r, -r), position.offset(r, r, r))) {
            val state = world.getBlockState(p)
            if (p.distSqr(position) <= r * r && world.isBlockBreakable(permissionEntity, playerThrown, p, state)) {
                if ((state.`is`(BlockTags.LEAVES) || state.`is`(BlockTags.FLOWERS)) && state.canBeReplaced()) {
                    val tool = Items.IRON_HOE.defaultInstance

                    // TODO (fortune) Better way of handling this
                    if (amplifier > 0) {
                        world.registryAccess()
                            .registryOrThrow(Registries.ENCHANTMENT)
                            .getHolder(Enchantments.FORTUNE)
                            .ifPresent {
                                tool.enchant(it, amplifier)
                            }
                    }

                    Block.dropResources(state, world, p, world.getBlockEntity(p), thrower, tool)
                }
            }
        }
    }
}
