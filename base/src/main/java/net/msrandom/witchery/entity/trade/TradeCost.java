package net.msrandom.witchery.entity.trade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public record TradeCost(Holder<Item> item, NumberProvider count, DataComponentPredicate components) {
    public static final Codec<TradeCost> CODEC = RecordCodecBuilder.create(
        i -> i.group(
                BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("id").forGetter(TradeCost::item),
                NumberProviders.CODEC.optionalFieldOf("count", ConstantValue.exactly(1)).forGetter(TradeCost::count),
                DataComponentPredicate.CODEC.optionalFieldOf("components", DataComponentPredicate.EMPTY).forGetter(TradeCost::components)
            )
            .apply(i, TradeCost::new)
    );

    public TradeCost(ItemLike item, int count) {
        this(item.asItem().builtInRegistryHolder(), ConstantValue.exactly(count), DataComponentPredicate.EMPTY);
    }

    public TradeCost(ItemLike item, NumberProvider count) {
        this(item.asItem().builtInRegistryHolder(), count, DataComponentPredicate.EMPTY);
    }

    public ItemCost toItemCost(LootContext lootContext, int additionalCost) {
        int count = Mth.clamp(this.count().getInt(lootContext) + additionalCost, 0, this.item().value().getDefaultMaxStackSize());
        return new ItemCost(this.item(), count, this.components());
    }
}
