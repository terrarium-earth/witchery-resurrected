package net.msrandom.witchery.brewing.potion

import net.minecraft.world.level.block.VineBlock
import net.minecraft.world.entity.Entity
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.tags.BlockTags
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.canReplace

class PotionVines : WitcheryPotion(MobEffectCategory.HARMFUL, 0x47049F), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    init {
        setIncurable()
    }

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        effectScale: Double,
        strengthModifier: Int
    ) {
        val state = Blocks.VINE.defaultBlockState().run {
            when (side) {
                Direction.NORTH -> setValue(VineBlock.NORTH, true)
                Direction.SOUTH -> setValue(VineBlock.SOUTH, true)
                Direction.WEST -> setValue(VineBlock.WEST, true)
                Direction.EAST -> setValue(VineBlock.EAST, true)
                else -> return
            }
        }

        val n = position.relative(side)

        run {
            var offsetY = 0
            while (
                canReplace(world, n.above(offsetY), permissionEntity, playerThrown) &&
                position.y + offsetY > 0 &&
                (amplifier > 0 || world.getBlockState(position.above(offsetY)).isSolid)
            ) {
                world.setBlock(n.above(offsetY), state, 3)
                --offsetY
            }
        }

        var offsetY = 1
        while (
            (
                canReplace(world, n.above(offsetY), permissionEntity, playerThrown) ||
                (
                    world.getBlockState(n.above(offsetY)).`is`(BlockTags.LEAVES) &&
                    world.checkPermissions(permissionEntity, n.above(offsetY), playerThrown)
                )
            ) &&
            world.getBlockState(position).isSolid &&
            position.y + offsetY < world.maxBuildHeight - 1
        ) {
            world.setBlock(n.above(offsetY), state, 3)
            ++offsetY
        }
    }
}

