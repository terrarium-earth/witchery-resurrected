package net.msrandom.witchery.brewing.actions

import net.msrandom.witchery.brewing.WitcheryBrewing
import com.mojang.datafixers.Products
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.item.Item
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields

typealias SimpleBrewActionFactory<T> = (nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean) -> T

interface BrewActionType<T : BrewAction> {
    val codec: MapCodec<T>
    val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>

    companion object {
        @JvmField
        val REGISTRY = WitcheryBrewing.REGISTRIES.builtIn<BrewActionType<*>>(WitcheryBrewing.identifier("brew_action_type"))

        @JvmStatic
        fun <T : BrewAction> commonFields(instance: RecordCodecBuilder.Instance<T>): Products.P3<RecordCodecBuilder.Mu<T>, HolderSet<Item>, Int, Boolean> = instance.group(
            RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("nullifiers", HolderSet.empty()).forGetter(BrewAction::nullifiers),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("yield_penalty", 0).forGetter(BrewAction::yieldPenalty),
            Codec.BOOL.optionalFieldOf("secret", false).forGetter(BrewAction::hidden),
        )
    }
}

class SimpleActionType<T : BrewAction>(private val factory: SimpleBrewActionFactory<T>) : BrewActionType<T> {
    override val codec: MapCodec<T> = RecordCodecBuilder.mapCodec {
        commonFields(it).apply(it, factory)
    }

    override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T> =
        ByteBufCodecs.BOOL.map({ factory(HolderSet.empty(), 0, it) }, BrewAction::hidden)
}
