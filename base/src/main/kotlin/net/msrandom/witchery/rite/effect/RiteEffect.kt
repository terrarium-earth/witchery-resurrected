package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.util.Unit
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.asTranslated

abstract class SimpleRiteEffect : RiteEffect<Unit>() {
    override fun initialContext(level: Level) = Unit.INSTANCE
}

abstract class RiteEffect<C : Any> {
    abstract val type: RiteEffectType<C, *>

    open val runInterval: Int
        get() = 20

    fun asStep(level: Level) = initialContext(level)?.let {
        RiteEffectStep(this, it)
    }

    abstract fun initialContext(level: Level): C?

    abstract fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: C): RiteStep.Result
    open fun upkeep(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: C) = RiteStep.UpkeepResult.Complete

    companion object {
        val CODEC: Codec<RiteEffect<*>> =
            RiteEffectType.REGISTRY.byNameCodec().dispatch(RiteEffect<*>::type, RiteEffectType<*, *>::codec)

        @JvmStatic
        fun translatedError(key: String) = "rite.${WitcheryResurrected.MOD_ID}.$key".asTranslated

        @JvmStatic
        fun sendError(key: String, player: Player?) = sendError(translatedError(key), player)

        @JvmStatic
        fun sendError(key: Component, player: Player?) {
            if (player == null || player.level().isClientSide) {
                return
            }

            player.displayClientMessage(key.copy().withStyle(ChatFormatting.RED), true)
        }
    }
}

interface RiteEffectType<C : Any, T : RiteEffect<C>> {
    fun codec(): MapCodec<T>
    fun contextCodec(): Codec<C>

    companion object {
        @JvmStatic
        val REGISTRY = REGISTRIES.builtIn<RiteEffectType<*, *>>(WitcheryResurrected.identifier("rite_effect_type"))
    }
}

fun interface SimpleRiteEffectType<T : RiteEffect<Unit>> : RiteEffectType<Unit, T> {
    override fun contextCodec(): Codec<Unit> = Unit.CODEC
}

data class RiteEffectStep<C : Any, T : RiteEffect<C>>(
    val effect: T,
    val context: C,
) : RiteStep {
    override val runInterval get() = effect.runInterval
    override val codec get() = CODEC

    override fun process(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
    ) = effect.update(level, pos, ticks, ritual, context)

    override fun upkeep(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite
    ) = effect.upkeep(level, pos, ticks, ritual, context)

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectStep<*, *>> = RiteEffectType.REGISTRY.byNameCodec().dispatchMap({ it.effect.type }, { type ->
            directCodec(type)
        })

        private fun <C : Any, T : RiteEffect<C>> directCodec(type: RiteEffectType<C, T>) =
            RecordCodecBuilder.mapCodec {
                it.group(
                    type.codec().fieldOf("Effect").forGetter(RiteEffectStep<C, T>::effect),
                    type.contextCodec().fieldOf("Context").forGetter(RiteEffectStep<C, T>::context),
                ).apply(it, ::RiteEffectStep)
            }
    }
}
