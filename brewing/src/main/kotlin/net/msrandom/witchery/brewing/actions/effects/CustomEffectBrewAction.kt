package net.msrandom.witchery.brewing.actions.effects

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.BrewBuilder
import net.msrandom.witchery.brewing.actions.BrewAction
import net.msrandom.witchery.brewing.actions.BrewActionType
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields
import net.msrandom.witchery.brewing.actions.BrewingActionSerializers
import net.msrandom.witchery.brewing.BrewingCauldronData
import net.msrandom.witchery.brewing.actions.BrewDataBuilder
import net.msrandom.witchery.brewing.actions.EffectBrewAction
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.util.asComponent
import java.util.Optional

class CustomEffectBrewAction(
    nullifiers: HolderSet<Item>,
    yieldPenalty: Int,
    hidden: Boolean,
    val brewEffect: BrewEffect,
    private val duration: Int,
    override val capacityRequired: Int,
) : BrewAction(nullifiers, yieldPenalty, hidden), EffectBrewAction {
    override val type get() = BrewingActionSerializers.brewEffect

    override val name: Component
        get() = brewEffect.name

    override val effectFactory: BrewBuilder.(stack: ItemStack) -> BlockItemBrewEffectInstance? = effect@{
        if (
            brewEffect.type != BrewEffect.BrewEffectType.EXCLUSIVE_EFFECT &&
            brewEffect.type != BrewEffect.BrewEffectType.RITUAL &&
            skipBlocks
        ) {
            return@effect null
        }

        val duration = if (brewEffect.isInstant) {
            1
        } else {
            duration * (modifiers.duration + 1)
        }

        BlockItemBrewEffectInstance(
            modifiers.amplifier,
            duration,
            modifiers.hasParticles,
            brewEffect,
            it,
        )
    }

    override fun setupRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        brewingData: BrewingCauldronData,
        stack: ItemStack,
        itemEntity: ItemEntity?,
    ) {
        if (brewEffect.type == BrewEffect.BrewEffectType.RITUAL) {
            brewEffect.setupRitual(cauldron, brewingData, stack, itemEntity)
        }
    }

    override fun bottle(data: BrewDataBuilder, capacityUsed: Int, forcedColor: DyeColor?): ItemStack {
        val effectInstance = data.effects.lastOrNull {
            it is BlockItemBrewEffectInstance && it.effect == brewEffect
        } ?: return ItemStack.EMPTY

        return brewEffect.bottle(data, effectInstance, capacityUsed, forcedColor)
    }

    override fun checkRuined(brewBuilder: BrewBuilder, capacityCounter: CapacityCounter) =
        capacityCounter.remaining < capacityRequired || brewEffect.checkRuined(brewBuilder, capacityCounter)

    override fun updateCapacity(counter: CapacityCounter) {
        counter.remaining -= capacityRequired
    }

    override fun appendHoverText(tooltipComponents: MutableList<Component>) {
        super.appendHoverText(tooltipComponents)
        tooltipComponents.add(brewEffect.description)
    }

    class Serializer : BrewActionType<CustomEffectBrewAction> {
        override val codec: MapCodec<CustomEffectBrewAction> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                it.group(
                    BrewEffect.REGISTRY.byNameCodec().fieldOf("effect").forGetter(CustomEffectBrewAction::brewEffect),
                    ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 1).forGetter(CustomEffectBrewAction::duration),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("capacity_required")
                        .forGetter(CustomEffectBrewAction::capacityRequired),
                )
            ).apply(it, ::CustomEffectBrewAction)
        }

        override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, CustomEffectBrewAction> = StreamCodec.composite(
            ByteBufCodecs.BOOL, CustomEffectBrewAction::hidden,
            ByteBufCodecs.registry(BrewEffect.REGISTRY.key()), CustomEffectBrewAction::brewEffect,
            ByteBufCodecs.VAR_INT, CustomEffectBrewAction::duration,
            ByteBufCodecs.VAR_INT, CustomEffectBrewAction::capacityRequired,
        ) { hidden, effect, duration, capacityRequired ->
            CustomEffectBrewAction(HolderSet.empty(), 0, hidden, effect, duration, capacityRequired)
        }
    }
}
