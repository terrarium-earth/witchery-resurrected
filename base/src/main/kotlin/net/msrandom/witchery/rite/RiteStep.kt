package net.msrandom.witchery.rite

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.effect.RiteEffectStep
import net.msrandom.witchery.rite.sacrifice.SacrificeStep
import net.neoforged.bus.api.IEventBus
import java.util.function.Function

interface RiteStep {
    val runInterval
        get() = 20

    val codec: MapCodec<out RiteStep>

    fun process(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite): Result
    fun upkeep(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite): UpkeepResult = UpkeepResult.Complete
    fun abort(level: Level, ritual: ActiveRite) {}
    fun postProcess(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite) {}

    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.builtIn<MapCodec<out RiteStep>>(WitcheryResurrected.identifier("rite_step_type"))

        @JvmField
        val CODEC: Codec<RiteStep> = REGISTRY.byNameCodec().dispatch(RiteStep::codec, Function.identity())

        fun bootstrap(bus: IEventBus) {
            ContentRegistrar(REGISTRY, WitcheryResurrected.MOD_ID).apply {
                register("sacrifice") { SacrificeStep.CODEC }
                register("effect") { RiteEffectStep.CODEC }

                initialize(bus)
            }
        }
    }

    enum class Result {
        Ongoing,
        Upkeep,
        Complete,
        Abort,
    }

    enum class UpkeepResult {
        Ongoing,
        Complete,
        Abort,
    }
}
