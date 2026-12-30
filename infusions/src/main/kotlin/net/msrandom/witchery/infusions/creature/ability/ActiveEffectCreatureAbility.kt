package net.msrandom.witchery.infusions.creature.ability

import com.mojang.serialization.MapCodec
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers

class ActiveEffectCreatureAbility(private val effect: MobEffectInstance) : CreatureAbility() {
    override val type: Type<*>
        get() = InfusionsCreatureAbilitySerializers.activeEffect

    override fun onActivate(level: Level, player: Player, elapsedTicks: Int, hit: HitResult?) {
        player.addEffect(MobEffectInstance(effect))
    }

    class Serializer : Type<ActiveEffectCreatureAbility> {
        override fun codec(): MapCodec<ActiveEffectCreatureAbility> =
            (MobEffectInstance.CODEC as MapCodec.MapCodecCodec<MobEffectInstance>)
                .codec()
                .xmap(::ActiveEffectCreatureAbility, ActiveEffectCreatureAbility::effect)
    }
}
