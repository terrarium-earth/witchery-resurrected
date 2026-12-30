package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.core.Direction
import net.minecraft.world.phys.AABB
import net.minecraft.core.BlockPos
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.BlockItem
import net.minecraft.world.level.Level
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.checkPermissions
import net.neoforged.neoforge.common.SpecialPlantable
import net.neoforged.neoforge.common.Tags

class PlantingBrewEffect : BrewEffect(0) {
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
        val r = radius + amplifier
        val entities = world.getEntitiesOfClass(
            ItemEntity::class.java,
            AABB.encapsulatingFullBlocks(position.offset(-r, -r, -r), position.offset(r, r, r))
        )

        if (entities.isEmpty()) {
            return
        }

        val seeds = mutableListOf<ItemStack>()
        for (itemEntity in entities) {
            val seedStack = itemEntity.item
            val isSeed =
                seedStack.`is`(Tags.Items.SEEDS) || seedStack.`is`(ItemTags.VILLAGER_PLANTABLE_SEEDS) || seedStack.item is SpecialPlantable

            if (position.distToCenterSqr(itemEntity.position()) <= r * r && isSeed) {
                seeds.add(seedStack)
            }
        }

        filled(radius + amplifier - 1) { x, y ->
            val index = seeds.size - 1
            if (index >= 0) {
                val seed = seeds[index]

                for (i in -2..2) {
                    val point = position.offset(x, i, y)

                    val seedItem = seed.item

                    val canPlant = if (seedItem is SpecialPlantable) {
                        seedItem.canPlacePlantAtPosition(seed, world, point.above(), Direction.DOWN)
                    } else {
                        seedItem is BlockItem && seedItem.block.defaultBlockState().canSurvive(world, point.above())
                    }

                    val canPlace = canPlant && world.checkPermissions(permissionEntity, point.above(), playerThrown) && (thrower !is Player || thrower.mayUseItemAt(point, Direction.UP, seed))

                    if (canPlace) {
                        if (seedItem is SpecialPlantable) {
                            seedItem.spawnPlantAtPosition(seed, world, point.above(), Direction.DOWN)
                        } else {
                            world.setBlock(point.above(), (seedItem as BlockItem).block.defaultBlockState(), 11)
                        }

                        seed.shrink(1)
                    }
                }

                if (seed.isEmpty) {
                    seeds.removeAt(index)
                }
            }
        }
    }
}
