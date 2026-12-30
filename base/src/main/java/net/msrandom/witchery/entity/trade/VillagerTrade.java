package net.msrandom.witchery.entity.trade;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.functions.SequenceFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import net.msrandom.witchery.WitcheryResurrected;
import net.msrandom.witchery.WitcheryResurrectedKt;
import net.msrandom.witchery.init.WitcheryComponents;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

// Swap to vanilla class in 26.1+. This is about as close to that as can be
public class VillagerTrade {
    public static final Codec<VillagerTrade> CODEC = RecordCodecBuilder.<VillagerTrade>create(
            i -> i.group(
                    TradeCost.CODEC.fieldOf("wants").forGetter(villagerTrade -> villagerTrade.wants),
                    TradeCost.CODEC.optionalFieldOf("additional_wants").forGetter(villagerTrade -> villagerTrade.additionalWants),
                    ItemStack.CODEC.fieldOf("gives").forGetter(villagerTrade -> villagerTrade.gives),
                    NumberProviders.CODEC.optionalFieldOf("max_uses", ConstantValue.exactly(4)).forGetter(villagerTrade -> villagerTrade.maxUses),
                            NumberProviders.CODEC.optionalFieldOf("xp", ConstantValue.exactly(1)).forGetter(villagerTrade -> villagerTrade.xp),
                            NumberProviders.CODEC
                        .optionalFieldOf("reputation_discount", ConstantValue.exactly(0.0F))
                        .forGetter(villagerTrade -> villagerTrade.reputationDiscount),
                    LootItemCondition.DIRECT_CODEC.optionalFieldOf("merchant_predicate").forGetter(villagerTrade -> villagerTrade.merchantPredicate),
                    LootItemFunctions.ROOT_CODEC.optionalFieldOf("given_item_modifier").forGetter(villagerTrade -> villagerTrade.givenItemModifier),
                    RegistryCodecs.homogeneousList(Registries.ENCHANTMENT)
                        .optionalFieldOf("double_trade_price_enchantments")
                        .forGetter(villagerTrade -> villagerTrade.doubleTradePriceEnchantments)
                )
                .apply(i, VillagerTrade::new)
        );

    public static final ResourceKey<Registry<VillagerTrade>> REGISTRY = WitcheryResurrectedKt.REGISTRIES.data(
        WitcheryResurrected.identifier("trade"),
        CODEC,
        (builder) -> kotlin.Unit.INSTANCE
    );

    public static final LootContextParam<Unit> ADDITIONAL_COST_COMPONENT_ALLOWED =
        new LootContextParam<>(WitcheryResurrected.identifier("additional_cost_component_allowed"));

    public static final LootContextParamSet VILLAGER_TRADE = LootContextParamSet
            .builder()
            .required(LootContextParams.ORIGIN)
            .required(LootContextParams.THIS_ENTITY)
            .required(ADDITIONAL_COST_COMPONENT_ALLOWED)
            .build();

    private final TradeCost wants;
    private final Optional<TradeCost> additionalWants;
    private final ItemStack gives;
    private final Optional<LootItemCondition> merchantPredicate;
    private final Optional<LootItemFunction> givenItemModifier;
    private final NumberProvider maxUses;
    private final NumberProvider xp;
    private final NumberProvider reputationDiscount;
    private final Optional<HolderSet<Enchantment>> doubleTradePriceEnchantments;

    private VillagerTrade(
            TradeCost wants,
            Optional<TradeCost> additionalWants,
            ItemStack gives,
            NumberProvider maxUses,
            NumberProvider xp,
            NumberProvider reputationDiscount,
            Optional<LootItemCondition> merchantPredicate,
            Optional<LootItemFunction> givenItemModifier,
            Optional<HolderSet<Enchantment>> doubleTradePriceEnchantments
    ) {
        this.wants = wants;
        this.additionalWants = additionalWants;
        this.gives = gives;
        this.maxUses = maxUses;
        this.xp = xp;
        this.reputationDiscount = reputationDiscount;
        this.merchantPredicate = merchantPredicate;
        this.givenItemModifier = givenItemModifier;
        this.doubleTradePriceEnchantments = doubleTradePriceEnchantments;
    }

    public @Nullable MerchantOffer getOffer(LootContext lootContext) {
        if (this.merchantPredicate.isPresent() && !this.merchantPredicate.get().test(lootContext)) {
            return null;
        }

        ItemStack result = this.gives.copy();
        int additionalCost = 0;
        if (givenItemModifier.isPresent()) {
            result = givenItemModifier.get().apply(result, lootContext);
            if (result.isEmpty()) {
                return null;
            }
        }

        Integer additionalTradeCost = result.remove(WitcheryComponents.getAdditionalTradeCost());
        if (additionalTradeCost != null) {
            additionalCost += additionalTradeCost;
        }

        if (this.doubleTradePriceEnchantments.isPresent()) {
            HolderSet<Enchantment> enchantments = this.doubleTradePriceEnchantments.get();
            ItemEnchantments itemEnchantments = result.get(DataComponents.STORED_ENCHANTMENTS);
            if (itemEnchantments != null && itemEnchantments.keySet().stream().anyMatch(enchantments::contains)) {
                additionalCost *= 2;
            }
        }

        ItemCost itemCost = this.wants.toItemCost(lootContext, additionalCost);
        if (itemCost.count() < 1) {
            return null;
        }

        Optional<ItemCost> additionalItemCost = this.additionalWants.map(tradeCost -> tradeCost.toItemCost(lootContext, 0));
        return additionalItemCost.isPresent() && additionalItemCost.get().count() < 1
            ? null
            : new MerchantOffer(
                itemCost,
                additionalItemCost,
                result,
                Math.max(this.maxUses.getInt(lootContext), 1),
                Math.max(this.xp.getInt(lootContext), 0),
                Math.max(this.reputationDiscount.getFloat(lootContext), 0.0F)
            );
    }

    public static VillagerTrade.Builder builder(TradeCost wants, ItemStack gives, int maxUses, int xp, float reputationDiscount) {
        return new VillagerTrade.Builder(
            wants, gives, ConstantValue.exactly(maxUses), ConstantValue.exactly(xp), ConstantValue.exactly(reputationDiscount)
        );
    }

    public static VillagerTrade.Builder builder(
        TradeCost wants, TradeCost additionalWants, ItemStack gives, int maxUses, int xp, float reputationDiscount
    ) {
        return new VillagerTrade.Builder(
                wants, gives, ConstantValue.exactly(maxUses), ConstantValue.exactly(xp), ConstantValue.exactly(reputationDiscount)
            )
            .additionalWants(additionalWants);
    }

    public static class Builder {
        private final TradeCost wants;
        private final ItemStack gives;
        private final NumberProvider maxUses;
        private final NumberProvider xp;
        private final NumberProvider reputationDiscount;
        private Optional<TradeCost> additionalWants = Optional.empty();
        private Optional<LootItemCondition> merchantPredicate = Optional.empty();
        private Optional<HolderSet<Enchantment>> doubleTradePriceEnchantments = Optional.empty();
        private final ImmutableList.Builder<LootItemFunction> givenItemModifiers = ImmutableList.builder();

        public Builder(
            TradeCost wants,
            ItemStack gives,
            NumberProvider maxUses,
            NumberProvider xp,
            NumberProvider reputationDiscount
        ) {
            this.wants = wants;
            this.gives = gives;
            this.maxUses = maxUses;
            this.xp = xp;
            this.reputationDiscount = reputationDiscount;
        }

        public VillagerTrade.Builder additionalWants(TradeCost additionalWants) {
            this.additionalWants = Optional.of(additionalWants);
            return this;
        }

        public VillagerTrade.Builder merchantPredicate(LootItemCondition merchantPredicate) {
            this.merchantPredicate = Optional.of(merchantPredicate);
            return this;
        }

        public VillagerTrade.Builder addModifier(LootItemFunction.Builder function) {
            this.givenItemModifiers.add(function.build());
            return this;
        }

        public final VillagerTrade.Builder addModifiers(LootItemFunction... functions) {
            return this.addModifiers(Arrays.asList(functions));
        }

        public VillagerTrade.Builder addModifiers(Collection<LootItemFunction> function) {
            this.givenItemModifiers.addAll(function);
            return this;
        }

        public VillagerTrade.Builder doubleTradePriceEnchantments(HolderSet<Enchantment> doubleTradePriceEnchantments) {
            this.doubleTradePriceEnchantments = Optional.of(doubleTradePriceEnchantments);
            return this;
        }

        public VillagerTrade build() {
            var modifiers = this.givenItemModifiers.build();

            Optional<LootItemFunction> modifier;

            if (modifiers.isEmpty()) {
                modifier = Optional.empty();
            } else if (modifiers.size() == 1) {
                modifier = Optional.of(modifiers.getFirst());
            } else {
                modifier = Optional.of(SequenceFunction.of(modifiers));
            }

            return new VillagerTrade(
                this.wants,
                this.additionalWants,
                this.gives,
                this.maxUses,
                this.xp,
                this.reputationDiscount,
                this.merchantPredicate,
                modifier,
                this.doubleTradePriceEnchantments
            );
        }
    }
}
