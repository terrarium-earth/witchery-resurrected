package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.util.isBlockBreakable

class FellingBrewEffect : BrewEffect(0x0) {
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
        val strength = amplifier.coerceAtLeast(0)
        val r = radius.coerceAtLeast(1)
        for (pos in BlockPos.betweenClosed(position.offset(-r, -r, -r), position.offset(r, r, r))) {
            if (pos.distSqr(position) <= r * r && world.isBlockBreakable(permissionEntity, playerThrown, pos)) {
                val state = world.getBlockState(pos)
                if (state.`is`(BlockTags.LOGS)) {
                    val tool = Items.IRON_AXE.defaultInstance

                    if (strength > 0) {
                        // TODO (fortune)
                        world.registryAccess()
                            .registryOrThrow(Registries.ENCHANTMENT)
                            .getHolder(Enchantments.FORTUNE)
                            .ifPresent {
                                tool.enchant(it, strength)
                            }
                    }

                    Block.dropResources(
                        state,
                        world as ServerLevel,
                        pos,
                        world.getBlockEntity(pos),
                        thrower,
                        tool,
                    )

                    world.removeBlock(pos, false)
                }
            }
        }
    }
}
