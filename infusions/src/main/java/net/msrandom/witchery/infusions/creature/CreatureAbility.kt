package net.msrandom.witchery.infusions.creature

import net.msrandom.witchery.infusions.WitcheryInfusions
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.core.Registry
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult

abstract class CreatureAbility {
    abstract val type: Type<*>?

    open fun extraActivationCost(level: Level, player: Player, elapsedTicks: Int, hit: HitResult?): Int {
        return 0
    }

    open fun onActivate(level: Level, player: Player, elapsedTicks: Int, hit: HitResult?) {
    }

    open fun tick(player: Player) {
    }

    fun interface Type<T : CreatureAbility> {
        fun codec(): MapCodec<T>

        companion object {
            val REGISTRY: Registry<Type<*>> =
                WitcheryInfusions.REGISTRIES.builtIn(WitcheryInfusions.identifier("creature_ability_type"))
        }
    }

    companion object {
        @JvmField
        val CODEC: Codec<CreatureAbility> = Type.REGISTRY.byNameCodec().dispatch(CreatureAbility::type, Type<*>::codec)
    }
}
