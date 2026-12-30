package net.msrandom.witchery.symbology.spell

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.findSourceOwner
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isAir
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.capability.IFluidHandler

class SpoutSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0x11F3FF
        size = 2f
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        val isHell = world.dimensionType().ultraWarm()

        val levelRequired = if (isHell) {
            3
        } else {
            1
        }

        val caster = spell.findSourceOwner()
        val playerCast = spell.playerCast

        if (spell.effectLevel == levelRequired) {
            if (hit.type == HitResult.Type.ENTITY) {
                hit as EntityHitResult
                setBlock(world, caster, playerCast, hit.entity.blockPosition())
            } else if (hit.type == HitResult.Type.BLOCK) {
                hit as BlockHitResult
                val fluidHandler = world.getCapability(Capabilities.FluidHandler.BLOCK, hit.blockPos, hit.direction)
                if (fluidHandler != null) {
                    val quantity = fluidHandler.fill(FluidStack(Fluids.WATER, fluidHandler.getTankCapacity(0)), IFluidHandler.FluidAction.EXECUTE)

                    if (quantity > 0) {
                        world.playSound(null, hit.blockPos, SoundEvents.PLAYER_SWIM, SoundSource.BLOCKS, 0.5f, world.randomPitch)
                    }
                } else {
                    val offset = if (!world.getBlockState(hit.blockPos).isSolid && hit.direction == Direction.UP) {
                        1
                    } else {
                        0
                    }

                    setBlock(world, caster, playerCast, hit.blockPos.relative(hit.direction).below(offset))
                }
            }
        } else if (!isHell) {
            var pos = when (hit) {
                is EntityHitResult -> hit.entity.blockPosition()
                is BlockHitResult -> hit.blockPos.relative(hit.direction)
                else -> null
            }

            if (pos == null) {
                return
            }

            if (hit is BlockHitResult && world.getBlockState(hit.blockPos).isSolid && hit.direction == Direction.UP) {
                pos = pos.below()
            }

            setBlock(world, caster, playerCast, pos)

            for (direction in Direction.entries) {
                setIfAir(world, caster, playerCast, pos.relative(direction))
            }
        }
    }

    private fun setBlock(world: Level, caster: Entity?, playerCast: Boolean, pos: BlockPos) {
        if (caster != null && world.isBlockBreakable(caster, playerCast, pos)) {
            world.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL)
        }
    }

    private fun setIfAir(world: Level, caster: Entity?, playerCast: Boolean, pos: BlockPos) {
        if (world.isAir(pos)) {
            setBlock(world, caster, playerCast, pos)
        }
    }
}
