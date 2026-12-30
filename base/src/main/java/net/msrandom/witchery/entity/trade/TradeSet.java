package net.msrandom.witchery.entity.trade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import kotlin.Unit;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import net.msrandom.witchery.WitcheryResurrected;
import net.msrandom.witchery.WitcheryResurrectedKt;

import java.util.Optional;

public record TradeSet(
        HolderSet<VillagerTrade> trades,
        NumberProvider amount,
        boolean allowDuplicates,
        Optional<ResourceLocation> randomSequence
) {
    public static final Codec<TradeSet> CODEC = RecordCodecBuilder.create(
        i -> i.group(
                RegistryCodecs.homogeneousList(VillagerTrade.REGISTRY).fieldOf("trades").forGetter(TradeSet::trades),
                NumberProviders.CODEC.fieldOf("amount").forGetter(TradeSet::amount),
                Codec.BOOL.optionalFieldOf("allow_duplicates", false).forGetter(TradeSet::allowDuplicates),
                ResourceLocation.CODEC.optionalFieldOf("random_sequence").forGetter(TradeSet::randomSequence)
            )
            .apply(i, TradeSet::new)
    );

    public static final ResourceKey<Registry<TradeSet>> REGISTRY = WitcheryResurrectedKt.REGISTRIES.data(
        WitcheryResurrected.identifier("trade_set"),
        CODEC,
        (builder) -> Unit.INSTANCE
    );

    public int calculateNumberOfTrades(LootContext lootContext) {
        return this.amount.getInt(lootContext);
    }
}
