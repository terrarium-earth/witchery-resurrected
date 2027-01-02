package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SaplingBlock
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance.Companion.coerceCovenMax
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.canReplace
import java.util.*

class GrowTreeBrewEffect : BrewEffect(0) {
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
    ) =
        grow(world, permissionEntity, playerThrown, position, side, amplifier, 0, stack)

    override fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        duration: Int,
        covenSize: Int,
        stack: ItemStack,
        amplifier: Int
    ): CauldronRitualStatus? {
        val target = ritualData.mainTarget(cauldron)
        val level = cauldron.targetLevel(target) ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        grow(level, cauldron.ritualInitiator, true, target.pos, Direction.UP, amplifier, covenSize, stack)

        return null
    }

    override fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        amplifier: Int,
        duration: Int,
        covenSize: Int,
        stack: ItemStack
    ) =
        grow(world, permissionEntity, true, position, side, amplifier, covenSize, stack)

    private fun grow(world: Level, permissionEntity: Entity?, playerThrown: Boolean, position: BlockPos, side: Direction, amplifier: Int, covenSize: Int, stack: ItemStack) {
        if (world.isClientSide) {
            return
        }

        val location = findBaseReplaceableBlock(world, position, side, permissionEntity, playerThrown) ?: return

        val registry = world.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE)

        val configuredFeature = getTree(world, location, amplifier.coerceCovenMax(covenSize), stack)
            .flatMap(registry::getHolder)

        configuredFeature.ifPresent {
            it.value().place(world as ServerLevel, world.chunkSource.generator, world.random, location)
        }
    }

    private fun getTree(level: Level, pos: BlockPos, strength: Int, stack: ItemStack): Optional<ResourceKey<ConfiguredFeature<*, *>>> {
        val block = Block.byItem(stack.item)

        if (block !is SaplingBlock) {
            return Optional.empty()
        }

        val grower = block.treeGrower
        val flowers = grower.hasFlowers(level, pos)
        val random = level.random

        val smallVariantPresent = if (flowers) {
            grower.flowers.isPresent || grower.tree.isPresent
        } else {
            grower.tree.isPresent
        }

        val secondarySmallVariantPresent = if (flowers) {
            grower.secondaryFlowers.isPresent || grower.secondaryTree.isPresent
        } else {
            grower.secondaryTree.isPresent
        }

        return if (grower.secondaryMegaTree.isPresent) {
            if (smallVariantPresent) {
                // If we have two mega variants, we need an amplifier higher than one for either of them(spruce)
                if (strength > 1) {
                    Optional.ofNullable(grower.getConfiguredMegaFeature(random))
                } else {
                    Optional.ofNullable(grower.getConfiguredFeature(random, flowers))
                }
            } else {
                // If we _only_ have mega variants, pick the secondary one as better(similarly to oak)
                if (strength > 1) {
                    grower.secondaryMegaTree
                } else {
                    grower.megaTree
                }
            }
        } else if (grower.megaTree.isPresent) {
            // If we have one mega variant, we need an amplifier higher than two for it (jungle)
            // Unless there is no normal variant at all, in which case pick the mega tree in all cases
            if (strength > 2 || !smallVariantPresent) {
                grower.megaTree
            } else {
                Optional.ofNullable(grower.getConfiguredFeature(random, flowers))
            }
        } else if (secondarySmallVariantPresent && strength > 1) {
            // If we have a secondary variant without mega variants, we need an amplifier higher than 1 for it(oak, mangrove)
            if (flowers && grower.secondaryFlowers.isPresent) {
                grower.secondaryFlowers
            } else {
                grower.secondaryTree
            }
        } else {
            // No mega or secondary variants, pick normal one if possible(acacia, azalea, birch, cherry)
            if (flowers && grower.flowers.isPresent) {
                grower.flowers
            } else {
                grower.tree
            }
        }
    }

    companion object {
        fun findBaseReplaceableBlock(world: Level, pos: BlockPos, side: Direction, entity: Entity?, playerThrown: Boolean): BlockPos? {
            val plantingPos = if (canReplace(world, pos, entity, playerThrown)) {
                var below = pos.below()

                while (canReplace(world, below, entity, playerThrown)) {
                    below = below.below()
                }

                below.above()
            } else if (side == Direction.UP) {
                pos.above()
            } else if (
                side != Direction.DOWN &&
                canReplace(world, pos.relative(side), entity, playerThrown) &&
                !canReplace(world, pos.offset(side.stepX, -1, side.stepZ), entity, playerThrown)
            ) {
                pos.relative(side)
            } else {
                null
            }

            if (plantingPos != null) {
                val replaceBlock = world.getBlockState(plantingPos)
                if (world.isBlockBreakable(entity, playerThrown, plantingPos, replaceBlock)) {
                    return plantingPos
                }
            }

            return null
        }
    }
}
