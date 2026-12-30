package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.Blocks
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.ItemStack
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundSource
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.util.*

class LevellingBrewEffect : BrewEffect(0) {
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
        level(permissionEntity, playerThrown, world, position, radius - 1, amplifier, 16)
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
    ) {
        level(permissionEntity, true, world, position.below(), amplifier * 3 + 3, amplifier, amplifier * 32 + 64)
    }

    private fun level(
        caster: Entity?,
        playerThrown: Boolean,
        world: Level,
        pos: BlockPos,
        radius: Int,
        amplifier: Int,
        defaultAmount: Int
    ) {
        var dirt = 0
        var stone = 0
        var sand = 0
        var sandstone = 0
        var netherrack = 0
        var endstone = 0

        // TODO Tags
        val hitState = world.getBlockState(pos)
        if (hitState.isOf(Blocks.DIRT)) {
            dirt += defaultAmount
        } else if (hitState.isOf(Blocks.STONE)) {
            stone += defaultAmount
        } else if (hitState.isOf(Blocks.SAND)) {
            sand += defaultAmount
        } else if (hitState.isOf(Blocks.SANDSTONE)) {
            sandstone += defaultAmount
        } else if (hitState.isOf(Blocks.NETHERRACK)) {
            netherrack += defaultAmount
        } else if (hitState.isOf(Blocks.END_STONE)) {
            endstone += defaultAmount
        }

        CircleUtils.filled(radius) { x, y ->
            for (i in 1..amplifier + 4) {
                val position = pos.offset(x, i, y)
                val state = world.getBlockState(position)

                if (!world.isAir(position, state)) {
                    continue
                }

                if (!world.isBlockBreakable(caster, playerThrown, position, state)) {
                    continue
                }

                if (!world.allowedToSet(caster, playerThrown, position, state)) {
                    continue
                }

                if (state.isOf(Blocks.STONE)) {
                    ++stone
                } else if (state.isOf(Blocks.SAND)) {
                    ++sand
                } else if (state.isOf(Blocks.SANDSTONE)) {
                    ++sandstone
                } else if (state.isOf(Blocks.NETHERRACK)) {
                    ++netherrack
                } else if (state.isOf(Blocks.END_STONE)) {
                    ++endstone
                } else {
                    ++dirt
                }
                world.removeBlock(position, false)
                world.addNewParticles(
                    ParticleTypes.SMOKE,
                    position.x + 0.5,
                    position.y.toDouble(),
                    position.z + 0.5,
                    0.0,
                    20,
                    0.5,
                    0.5
                )
            }
        }

        CircleUtils.filled(radius) { x, y ->
            for (i in amplifier + 4 downTo 0) {
                val position = pos.offset(x, -i, y)

                if (!canReplace(world, position, caster, playerThrown)) {
                    continue
                }

                if (endstone > 0) {
                    --endstone
                    world.setBlock(position, Blocks.END_STONE.defaultBlockState(), Block.UPDATE_ALL)
                } else if (netherrack > 0) {
                    --netherrack
                    world.setBlock(position, Blocks.NETHERRACK.defaultBlockState(), Block.UPDATE_ALL)
                } else if (sandstone > 0) {
                    --sandstone
                    world.setBlock(position, Blocks.SANDSTONE.defaultBlockState(), Block.UPDATE_ALL)
                } else if (sand > 0) {
                    --sand
                    world.setBlock(position, Blocks.SAND.defaultBlockState(), Block.UPDATE_ALL)
                } else if (stone > 0) {
                    --stone
                    world.setBlock(position, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL)
                } else {
                    if (dirt <= 0) {
                        return@filled
                    }
                    --dirt
                    world.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL)
                }
                world.addNewParticles(
                    ParticleTypes.SMOKE,
                    position.x + 0.5,
                    position.y.toDouble(),
                    position.z + 0.5,
                    0.0,
                    20,
                    0.5,
                    0.5
                )
            }
        }
        world.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1f, 2f)
    }
}
