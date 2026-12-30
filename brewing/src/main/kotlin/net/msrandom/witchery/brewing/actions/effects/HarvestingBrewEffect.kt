package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.gameevent.GameEvent
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.checkPermissions

class HarvestingBrewEffect : BrewEffect(0) {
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
            for (h in -1..1) {
                val point = position.offset(x, h, y)
                val state = world.getBlockState(point)
                val block = state.block

                if (block !is BushBlock || !world.checkPermissions(permissionEntity, point, playerThrown)) {
                    continue
                }

                val tool = Items.IRON_HOE.defaultInstance

                val fortune = (amplifier - 1).coerceAtLeast(0)
                if (fortune > 0) {
                    // TODO (fortune)
                    world.registryAccess()
                        .registryOrThrow(Registries.ENCHANTMENT)
                        .getHolder(Enchantments.FORTUNE)
                        .ifPresent {
                            tool.enchant(it, fortune)
                        }
                }

                Block.dropResources(state, world, point, world.getBlockEntity(point), thrower, tool)

                world.removeBlock(point, false)
                if (world.random.nextInt(++stage) == 0) {
                    world.gameEvent(GameEvent.BLOCK_DESTROY, point, GameEvent.Context.of(state))
                }
            }
        }
    }
}
