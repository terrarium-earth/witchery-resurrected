package net.msrandom.witchery.brewing.actions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.HolderSet
import net.minecraft.world.item.ItemStack
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.Item
import net.msrandom.witchery.brewing.actions.BrewActionType.Companion.commonFields

class UpgradeBrewAction(
    nullifiers: HolderSet<Item>,
    yieldPenalty: Int,
    hidden: Boolean,
    val upgrade: Type,
    val increase: Int,
    val limit: Int,
) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.upgrade

    override fun augmentBrew(brewBuilder: BrewBuilder, stack: ItemStack) {
        super.augmentBrew(brewBuilder, stack)

        when (upgrade) {
            Type.DURATION -> if (brewBuilder.modifiers.duration < limit && (brewBuilder.totalDuration < 7 || brewBuilder.unlimitedUpgrades)) {
                brewBuilder.modifiers.duration += increase
                brewBuilder.totalDuration += increase
            }

            Type.POWER -> if (brewBuilder.modifiers.amplifier < limit && (brewBuilder.totalPower < 7 || brewBuilder.unlimitedUpgrades)) {
                brewBuilder.modifiers.amplifier += increase
                brewBuilder.totalPower += increase
            }

            Type.EXTENT -> if (brewBuilder.data.extent < limit) brewBuilder.data.extent += increase
            Type.LINGER -> if (brewBuilder.data.linger < limit) brewBuilder.data.linger += increase
        }
    }

    enum class Type : StringRepresentable {
        DURATION,
        POWER,
        EXTENT,
        LINGER;

        override fun getSerializedName() = name.lowercase()
    }

    class Serializer : BrewActionType<UpgradeBrewAction> {
        override val codec: MapCodec<UpgradeBrewAction> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                it.group(
                    StringRepresentable.fromValues(Type.entries::toTypedArray).fieldOf("upgrade").forGetter(UpgradeBrewAction::upgrade),
                    ExtraCodecs.POSITIVE_INT.optionalFieldOf("increase", 1).forGetter(UpgradeBrewAction::increase),
                    ExtraCodecs.POSITIVE_INT.fieldOf("limit").forGetter(UpgradeBrewAction::limit),
                )
            ).apply(it, ::UpgradeBrewAction)
        }

        override val streamCodec: StreamCodec<in RegistryFriendlyByteBuf, UpgradeBrewAction> = StreamCodec.composite(
            ByteBufCodecs.BOOL, UpgradeBrewAction::hidden,
            ByteBufCodecs.idMapper(Type.entries::get, Type::ordinal), UpgradeBrewAction::upgrade,
            ByteBufCodecs.VAR_INT, UpgradeBrewAction::increase,
            ByteBufCodecs.VAR_INT, UpgradeBrewAction::limit,
        ) { hidden, upgrade, increase, limit ->
            UpgradeBrewAction(HolderSet.empty(), 0, hidden, upgrade, increase, limit)
        }
    }
}
