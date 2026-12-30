package net.msrandom.witchery.infusions.creature.ability

import com.mojang.serialization.MapCodec
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.infusions.creature.InfusionsCreatureAbilitySerializers

class PassiveEffectCreatureAbility(private val effect: MobEffectInstance) : CreatureAbility() {
    override val type
        get() = InfusionsCreatureAbilitySerializers.passiveEffect

    override fun tick(player: Player) {
        if (player.level().isClientSide) {
            return
        }

        if (!player.hasEffect(effect.effect)) {
            player.addEffect(MobEffectInstance(effect))
        }
    }

    class Serializer : Type<PassiveEffectCreatureAbility> {
        override fun codec(): MapCodec<PassiveEffectCreatureAbility> =
            (MobEffectInstance.CODEC as MapCodec.MapCodecCodec<MobEffectInstance>)
                .codec()
                .xmap(::PassiveEffectCreatureAbility, PassiveEffectCreatureAbility::effect)
    }
}
