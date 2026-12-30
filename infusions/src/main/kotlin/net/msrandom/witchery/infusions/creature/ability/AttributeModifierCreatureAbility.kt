package net.msrandom.witchery.infusions.creature.ability

import net.msrandom.witchery.infusions.WitcheryInfusions
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.infusions.creature.CreatureAbility
import net.msrandom.witchery.transformation.TraitAttributeModifierData

class AttributeModifierCreatureAbility(
    val attribute: Holder<Attribute>,
    val modifier: AttributeModifier,
) : CreatureAbility() {
    override val type
        get() = TYPE

    constructor(
        attribute: Holder<Attribute>,
        modifierData: TraitAttributeModifierData,
    ) : this(attribute, AttributeModifier(MODIFIER_ID, modifierData.amount, modifierData.operation))

    override fun tick(player: Player) {
        if (player.tickCount % 20 == 0) {
            player.getAttribute(attribute)?.addOrUpdateTransientModifier(modifier)
        }
    }

    companion object {
        @JvmField
        val MODIFIER_ID = WitcheryInfusions.identifier("creature_ability")

        private val CODEC: MapCodec<AttributeModifierCreatureAbility> = RecordCodecBuilder.mapCodec {
            it.group(
                Attribute.CODEC.fieldOf("attribute").forGetter(AttributeModifierCreatureAbility::attribute),
                TraitAttributeModifierData.MAP_CODEC.xmap({
                    AttributeModifier(
                        MODIFIER_ID,
                        it.amount,
                        it.operation,
                    )
                }, {
                    TraitAttributeModifierData(
                        it.amount,
                        it.operation,
                    )
                }).forGetter(AttributeModifierCreatureAbility::modifier),
            ).apply(it, ::AttributeModifierCreatureAbility)
        }

        @JvmField
        val TYPE = Type(::CODEC)
    }
}
