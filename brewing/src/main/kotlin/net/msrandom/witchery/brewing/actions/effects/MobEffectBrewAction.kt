package net.msrandom.witchery.brewing.actions.effects

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.actions.BrewBuilder
import net.msrandom.witchery.brewing.actions.BrewAction
import net.msrandom.witchery.brewing.actions.BrewActionType
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields
import net.msrandom.witchery.brewing.actions.BrewingActionSerializers
import net.msrandom.witchery.brewing.actions.EffectBrewAction
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

data class StrengthLimit(val normal: Int, val increased: Int) {
    companion object {
        val DEFAULT = StrengthLimit(10, 10)

        @JvmField
        val VALUE_CODEC: Codec<Int> = Codec.INT.validate {
            if (it == -1 || it > 0) {
                DataResult.success(it)
            } else {
                DataResult.error { "Value must be either -1 or higher than 0: $it" }
            }
        }

        @JvmField
        val CODEC: Codec<StrengthLimit> = Codec.withAlternative(RecordCodecBuilder.create {
            it.group(
                VALUE_CODEC.fieldOf("normal").forGetter(StrengthLimit::normal),
                VALUE_CODEC.fieldOf("increased").forGetter(StrengthLimit::increased),
            ).apply(it, ::StrengthLimit)
        }, VALUE_CODEC.flatComapMap({ StrengthLimit(it, it) }, {
            if (it.normal == it.increased) {
                DataResult.success(it.normal)
            } else {
                DataResult.error { "Can not serialize power limit ${it.normal}..${it.increased} as a single value" }
            }
        }))
    }
}

class MobEffectBrewAction(
    nullifiers: HolderSet<Item>,
    yieldPenalty: Int,
    hidden: Boolean,
    private val normalPotion: Holder<MobEffect>,
    private val inversePotion: Optional<Holder<MobEffect>>,
    private val normalDuration: Int,
    private val inverseDuration: Optional<Int>,
    private val strengthLimit: StrengthLimit,
    private val isCurse: Boolean,
    override val capacityRequired: Int,
    val effectLevel: Optional<Int>,
) : BrewAction(nullifiers, yieldPenalty, hidden), EffectBrewAction {
    override val type get() = BrewingActionSerializers.potionEffect

    override val name: Component
        get() = normalPotion.value().descriptionId.asTranslated

    override val effectFactory: BrewBuilder.(ItemStack) -> PotionItemBrewEffectInstance? = effect@{
        val potion = if (modifiers.inverted) {
            inversePotion.orElse(normalPotion)
        } else {
            normalPotion
        }

        if (skipEntities) {
            if (WitcheryBrewPotion.brew(potion) == null) {
                // No block effects, so we only have entity effects and thus do not need to apply this at all if we're skipping those
                return@effect null
            }

            if (skipBlocks) {
                return@effect null
            }
        }

        val effectAmplifier = modifiers.amplifier

        val duration = if (modifiers.inverted) {
            inverseDuration.orElse(normalDuration)
        } else {
            normalDuration
        }

        // TODO This curse duration handling does not seem correct. Double check it
        val effectDuration = if (potion.value().isInstantenous) {
            1
        } else {
            (modifiers.duration + 1) * duration
        }

        val curseDuration = if (isCurse) {
            duration * 10000
        } else {
            effectDuration
        }

        val effect = MobEffectInstance(potion, effectDuration, effectAmplifier, false, modifiers.hasParticles)

        val powerLimit = if (increasedPowerLimit) {
            strengthLimit.increased
        } else {
            strengthLimit.normal
        }

        val serializedCurseDuration = if (effectDuration == curseDuration) {
            Optional.empty()
        } else {
            Optional.of(curseDuration)
        }

        PotionItemBrewEffectInstance(effect, serializedCurseDuration, skipBlocks, skipEntities, powerLimit)
    }

    override fun checkRuined(brewBuilder: BrewBuilder, capacityCounter: CapacityCounter) =
        capacityCounter.remaining < capacityRequired

    override fun updateCapacity(counter: CapacityCounter) {
        counter.remaining -= capacityRequired
    }

    private fun description(effect: Holder<MobEffect>): Component {
        val id = effect.key?.location()

        return if (id != null && id.namespace == ResourceLocation.DEFAULT_NAMESPACE) {
            "effect.${WitcheryBrewing.MOD_ID}.${id.path}.description".asTranslated
        } else {
            "${effect.value().descriptionId}.description".asTranslated
        }
    }

    override fun appendHoverText(tooltipComponents: MutableList<Component>) {
        super.appendHoverText(tooltipComponents)

        tooltipComponents.add(description(normalPotion))

        val inverted = inversePotion.getOrNull() ?: return

        tooltipComponents.add(
            translationComponent(
                "${BrewingItems.witchesBrewsBook.descriptionId}.tooltip.inverted",
                description(inverted),
            )
        )
    }

    class Type : BrewActionType<MobEffectBrewAction> {
        override val codec: MapCodec<MobEffectBrewAction> = RecordCodecBuilder.mapCodec {
            val commonFields = commonFields(it)

            it.group(
                commonFields.t1(),
                commonFields.t2(),
                commonFields.t3(),
                MobEffect.CODEC.fieldOf("potion").forGetter(MobEffectBrewAction::normalPotion),
                MobEffect.CODEC.optionalFieldOf("inverted_potion").forGetter(MobEffectBrewAction::inversePotion),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 1).forGetter(MobEffectBrewAction::normalDuration),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("inverted_duration").forGetter(MobEffectBrewAction::inverseDuration),
                StrengthLimit.CODEC.optionalFieldOf("power_limit", StrengthLimit.DEFAULT).forGetter(MobEffectBrewAction::strengthLimit),
                Codec.BOOL.optionalFieldOf("curse", false).forGetter(MobEffectBrewAction::isCurse),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("capacity_required").forGetter(MobEffectBrewAction::capacityRequired),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("level_group").forGetter(MobEffectBrewAction::effectLevel),
            ).apply(it, ::MobEffectBrewAction)
        }

        override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, MobEffectBrewAction>
            get() = TODO("Not yet implemented")
    }
}
