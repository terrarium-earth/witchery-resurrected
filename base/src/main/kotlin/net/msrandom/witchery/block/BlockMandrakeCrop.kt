package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.stats.Stats
import net.minecraft.world.Difficulty
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.util.addNewParticles

class BlockMandrakeCrop(properties: Properties) : BlockWitchCrop(properties) {
    override fun augmentGrowthChance(original: Float) = super.augmentGrowthChance(original) / 1.5f

    override fun playerDestroy(level: Level, player: Player, pos: BlockPos, state: BlockState, blockEntity: BlockEntity?, stack: ItemStack) {
        if (level.difficulty == Difficulty.PEACEFUL) {
            return super.playerDestroy(level, player, pos, state, blockEntity, stack)
        }

        if (!isMaxAge(state)) {
            return super.playerDestroy(level, player, pos, state, blockEntity, stack)
        }

        val mandrakeSpawnChance = if (level.isDay) {
            0.9
        } else {
            0.1
        }

        if (level.random.nextDouble() > mandrakeSpawnChance) {
            return super.playerDestroy(level, player, pos, state, blockEntity, stack)
        }

        player.awardStat(Stats.BLOCK_MINED.get(this))
        player.causeFoodExhaustion(0.005F)

        val mandrake = WitcheryEntities.mandrake.create(level)!!

        mandrake.moveTo(pos.x + 0.5, pos.y + 0.05, pos.z + 0.5, 0.0f, 0.0f)
        level.addFreshEntity(mandrake)
        level.addNewParticles(ParticleTypes.POOF, mandrake.x, mandrake.y, mandrake.z, xOffset = 0.5)
    }
}
