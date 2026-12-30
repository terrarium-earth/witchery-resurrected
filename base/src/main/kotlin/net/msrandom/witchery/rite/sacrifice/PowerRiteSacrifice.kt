package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.Codec
import io.netty.buffer.ByteBuf
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.PowerSources
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.rite.effect.RiteEffect
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated

class PowerRiteSacrifice(val powerRequired: Int) : RiteSacrifice<Unit, Unit, Unit>() {
    override val type get() = Type

    override fun prepareIfMatches(
        world: Level,
        pos: BlockPos,
        maxDistance: Int,
        matchActions: MutableList<Runnable>,
        context: Unit,
    ) = EMPTY_MATCH_RESULT

    override fun consume(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        matchResult: Unit,
        processingContext: Unit,
    ): SacrificeConsumptionResult {
        val powerSource = PowerSources.findClosestPowerSource(level, pos) ?: run {
            RiteEffect.sendError("no_altar", ritual.findInitiatingPlayer(level))
            return SacrificeConsumptionResult.Failed
        }

        if (powerSource.tryUse(powerRequired)) {
            return SacrificeConsumptionResult.Successful
        } else {
            RiteEffect.sendError("insufficient_altar_power", ritual.findInitiatingPlayer(level))

            return SacrificeConsumptionResult.Failed
        }
    }

    override fun getDescription(time: Float) = listOf(
        "\n".asComponent
            .append("${WitcheryResurrected.MOD_ID}.book.altar_power".asTranslated.withStyle(ChatFormatting.DARK_GRAY))
            .append(powerRequired.toString().asComponent.withStyle(ChatFormatting.BLACK))
    )

    override fun processingContext() = Unit.INSTANCE

    object Type : NoContextSacrificeType<Unit> {
        override val key get() = "power"

        override val codec: Codec<PowerRiteSacrifice> = ExtraCodecs.POSITIVE_INT
            .xmap(::PowerRiteSacrifice, PowerRiteSacrifice::powerRequired)

        override val streamCodec: StreamCodec<ByteBuf, PowerRiteSacrifice> =
            ByteBufCodecs.VAR_INT.map(::PowerRiteSacrifice, PowerRiteSacrifice::powerRequired)

        override fun prepareMatchContext(
            level: Level,
            pos: BlockPos,
            maxDistance: Int,
            bounds: AABB,
            circlesFound: List<RitualCircle>
        ) = Unit.INSTANCE
    }
}
