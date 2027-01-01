package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.util.asTranslated

class EffectModifierBrewAction(nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean, val modifier: Type) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.modifier

    override fun augmentBrew(brewBuilder: BrewBuilder, stack: ItemStack) {
        super.augmentBrew(brewBuilder, stack)

        when (modifier) {
            Type.NO_PARTICLES -> brewBuilder.modifiers.hasParticles = false
            Type.INVERT -> brewBuilder.modifiers.inverted = true
            Type.SKIP_BLOCK_EFFECTS -> brewBuilder.skipBlocks = true
            Type.SKIP_ENTITY_EFFECTS -> brewBuilder.skipEntities = true
            Type.INCREASE_POWER_LIMIT -> brewBuilder.increasedPowerLimit = true
        }
    }

    override fun appendHoverText(tooltipComponents: MutableList<Component>) {
        super.appendHoverText(tooltipComponents)
        tooltipComponents.add("${BrewingItems.witchesBrewsBook.descriptionId}.tooltip.modifier.${modifier.serializedName}".asTranslated)
    }

    enum class Type : StringRepresentable {
        NO_PARTICLES,
        INVERT,
        SKIP_BLOCK_EFFECTS,
        SKIP_ENTITY_EFFECTS,
        INCREASE_POWER_LIMIT;

        override fun getSerializedName() = name.lowercase()
    }

    class Serializer : BrewActionType<EffectModifierBrewAction> {
        override val codec: MapCodec<EffectModifierBrewAction> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                StringRepresentable.fromValues(Type.entries::toTypedArray).fieldOf("modifier").forGetter(EffectModifierBrewAction::modifier)
            ).apply(it, ::EffectModifierBrewAction)
        }

        override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, EffectModifierBrewAction> = StreamCodec.composite(
            ByteBufCodecs.BOOL, EffectModifierBrewAction::hidden,
            ByteBufCodecs.idMapper(Type.entries::get, Type::ordinal), EffectModifierBrewAction::modifier,
        ) { hidden, modifier ->
            EffectModifierBrewAction(HolderSet.empty(), 0, hidden, modifier)
        }
    }
}
