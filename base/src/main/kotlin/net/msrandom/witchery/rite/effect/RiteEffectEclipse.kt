package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import it.unimi.dsi.fastutil.objects.Object2LongMap
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.minecraft.world.level.dimension.DimensionType
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.sendOverlayMessage

class RiteEffectEclipse(private val cooldown: Int) : SimpleRiteEffect() {
    override val type
        get() = WitcheryRiteEffectTypes.totalEclipse

    override val runInterval: Int
        get() = 30

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        if (!level.isClientSide) {
            val dimensionType = level.dimensionType()

            if (cooldown > 0L && level.players().size > 1 && lastEclipseTimes.containsKey(dimensionType)) {
                val lastActivation = lastEclipseTimes.getLong(dimensionType)

                if (level.gameTime < lastActivation + cooldown) {
                    ritual.findInitiatingPlayer(level)?.sendOverlayMessage(
                        translatedError("eclipse.cooldown").withStyle(ChatFormatting.RED)
                    )
                    return RiteStep.Result.Abort
                }
            }
            (level as ServerLevel).dayTime = 18000L
            lastEclipseTimes.put(dimensionType, level.gameTime)
        }
        return RiteStep.Result.Complete
    }

    companion object {
        val CODEC: MapCodec<RiteEffectEclipse> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("cooldown", 0).forGetter(RiteEffectEclipse::cooldown)
            ).apply(it, ::RiteEffectEclipse)
        }

        private val lastEclipseTimes: Object2LongMap<DimensionType> = Object2LongOpenHashMap()
    }
}
