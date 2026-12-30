package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.util.Unit
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.block.BlockBarrier
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.util.CircleUtils
import net.msrandom.witchery.util.checkPlayerPermissions

class RiteEffectProtection(
    radius: Int,
    private val height: Int,
    upkeepPowerCost: Int,
    costInterval: Int,
    private val blockPlayers: Boolean,
    ticksToLive: Int,
) : RiteEffectProtectionCircle(radius, upkeepPowerCost, costInterval, ticksToLive) {
    override val type
        get() = WitcheryRiteEffectTypes.protection

    override fun update(level: Level, pos: BlockPos, radius: Int, ticks: Int, rite: ActiveRite) {
        if (ticks % 20L != 0L) {
            return
        }

        val actor = rite.findInitiatingPlayer(level)

        CircleUtils.filled(radius) { x, z ->
            updateBlock(level, pos.offset(x, -1, z), actor)
            updateBlock(level, pos.offset(x, height, z), actor)
        }

        CircleUtils.hollow(radius) { x, z ->
            updateColumn(level, pos.offset(x, 0, z), actor)
        }
    }

    private fun updateColumn(world: Level, pos: BlockPos, actor: Player?) {
        for (y in BlockPos.betweenClosed(pos, pos.above(height - 1))) {
            updateBlock(world, y, actor)
        }
    }

    private fun updateBlock(world: Level, pos: BlockPos, actor: Player?) {
        val state = world.getBlockState(pos)
        val isBarrier = state.block === WitcheryBlocks.barrier
        if ((state.block === Blocks.AIR || state.canBeReplaced() || isBarrier) && world.checkPlayerPermissions(actor, pos)) {
            BlockBarrier.setBlock(world, pos, TICKS_TO_LIVE_WITHOUT_PULSE, blockPlayers, actor, isBarrier)
        }
    }

    companion object {
        val CODEC: MapCodec<RiteEffectProtection> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.fieldOf("radius").forGetter(RiteEffectProtection::radius),
                Codec.INT.fieldOf("height").forGetter(RiteEffectProtection::height),
                Codec.INT.fieldOf("power").forGetter(RiteEffectProtection::upkeepPowerCost),
                Codec.INT.fieldOf("power_draw_interval").forGetter(RiteEffectProtection::costInterval),
                Codec.BOOL.fieldOf("block_players").forGetter(RiteEffectProtection::blockPlayers),
                Codec.INT.optionalFieldOf("lifetime", 0).forGetter(RiteEffectProtection::ticksToLive)
            ).apply(it, ::RiteEffectProtection)
        }

        private const val TICKS_TO_LIVE_WITHOUT_PULSE = 30
    }
}
