package net.msrandom.witchery.data.trades

import net.minecraft.advancements.critereon.EntityEquipmentPredicate
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator
import net.msrandom.witchery.entity.trade.TradeSet
import net.msrandom.witchery.entity.trade.VillagerTrade
import net.msrandom.witchery.extensions.MobMerchant
import net.msrandom.witchery.extensions.MobMerchant.Companion.AnimalTrade
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.items.WitcheryEquipmentItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.tags.LateBound
import net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.Optional
import java.util.concurrent.CompletableFuture

class MobMerchantInfoProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val trades = provider.lookupOrThrow(VillagerTrade.REGISTRY)
        val builder = builder(MobMerchant.MobMerchantInfo.DATA_MAP)

        fun add(
            entityType: EntityType<*>,
            tradeSets: List<TradeSet>,
            trader: EntityPredicate = EntityPredicate.Builder.entity().build(),
        ) {
            builder.add(
                entityType.builtInRegistryHolder(),
                MobMerchant.MobMerchantInfo(
                    LateBound(
                        HolderSet.direct(
                            { it: TradeSet -> Holder.direct(it) },
                            tradeSets,
                        )
                    ),
                    trader,
                    Optional.of(HolderSet.direct(WitcheryGeneralItems.polynesiaCharm.builtInRegistryHolder())),
                ),
                false
            )
        }

        add(EntityType.PIG, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(pigStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(pigTreefyd),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(pigRedMushroom),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(pigBrownMushroom),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(pigEmerald),
                    BinomialDistributionGenerator.binomial(1, 0.02f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(pigDiamond),
                    BinomialDistributionGenerator.binomial(1, 0.01f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.HORSE, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(horseStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(horseTreefyd),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(horseSaddle),
                    BinomialDistributionGenerator.binomial(1, 0.01f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.WOLF, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(meatStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(wolfTreefyd),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(wolfBone),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(wolfEmerald),
                    BinomialDistributionGenerator.binomial(1, 0.02f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(wolfDiamond),
                    BinomialDistributionGenerator.binomial(1, 0.01f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.CAT, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(catStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(catTreefyd),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.MOOSHROOM, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(mooshroomStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(mooshroomTreefyd),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.COW, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(wheatStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    HolderSet.direct(trades.getOrThrow(wheatTreefyd)),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.CHICKEN, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(wheatSeedsStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    HolderSet.direct(trades.getOrThrow(wheatSeedsTreefyd)),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    HolderSet.direct(trades.getOrThrow(WHEAT_SEEDS_FEATHER)),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    HolderSet.direct(trades.getOrThrow(WHEAT_SEEDS_EGG)),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.SHEEP, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(wheatStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    HolderSet.direct(trades.getOrThrow(wheatTreefyd)),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.SQUID, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(codStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    HolderSet.direct(trades.getOrThrow(codTreefyd)),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    HolderSet.direct(trades.getOrThrow(codInkSac)),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(EntityType.BAT, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(batStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(batTreefyd),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )

            add(
                TradeSet(
                    trades.getOrThrow(batWoolOfBat),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
        })

        //TODO (release)
        // axolotl
        // cave spider
        // armadillo
        // bee
        // camel
        // ocelot
        // donkey
        // fox
        // frog
        // goat
        // llama & trader llama
        // mule
        // panda
        // parrot
        // polar bear
        // rabbit
        // sniffer
        // strider
        // zoglin & hoglin?
        // turtle
        // skeleton & zombie horses
        // glow squid
        // cod, pufferfish, salmon, tropical fish
        // dolphin

        add(EntityType.SPIDER, buildList {
            add(
                TradeSet(
                    trades.getOrThrow(spiderStandard),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(spiderTreefyd),
                    BinomialDistributionGenerator.binomial(1, 0.03f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(spiderString),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
            add(
                TradeSet(
                    trades.getOrThrow(spiderCobweb),
                    ConstantValue.exactly(1f),
                    false,
                    Optional.empty(),
                )
            )
        })

        add(
            EntityType.CREEPER,
            buildList {
                add(
                    TradeSet(
                        trades.getOrThrow(creeperStandard),
                        ConstantValue.exactly(1f),
                        false,
                        Optional.empty(),
                    )
                )

                add(
                    TradeSet(
                        trades.getOrThrow(creeperSpectralDust),
                        BinomialDistributionGenerator.binomial(1, 0.05f),
                        false,
                        Optional.empty(),
                    )
                )

                add(
                    TradeSet(

                        trades.getOrThrow(creeperTreefydSeeds),
                        BinomialDistributionGenerator.binomial(1, 0.12f),
                        false,
                        Optional.empty(),
                    )
                )

                add(
                    TradeSet(

                        trades.getOrThrow(creeperHeart),
                        BinomialDistributionGenerator.binomial(1, 0.02f),
                        false,
                        Optional.empty(),
                    )
                )
            },
            EntityPredicate.Builder.entity().equipment(
                EntityEquipmentPredicate.Builder.equipment()
                    .chest(ItemPredicate.Builder.item().of(WitcheryEquipmentItems.WITCH_ROBES))
            ).build(),
        )

        add(
            EntityType.PIGLIN,
            buildList {
                add(
                    TradeSet(
                        trades.getOrThrow(piglinStandard1),
                        ConstantValue.exactly(1f),
                        false,
                        Optional.empty(),
                    )
                )

                add(
                    TradeSet(

                        trades.getOrThrow(piglinStandard2),
                        ConstantValue.exactly(1f),
                        false,
                        Optional.empty(),
                    )
                )

                add(
                    TradeSet(

                        trades.getOrThrow(piglinStandard3),
                        ConstantValue.exactly(1f),
                        false,
                        Optional.empty(),
                    )
                )

                add(
                    TradeSet(
                        HolderSet.direct(trades.getOrThrow(goldIngotEnderPearl)),
                        ConstantValue.exactly(1f),
                        false,
                        Optional.empty(),
                    )
                )

                add(
                    TradeSet(
                        trades.getOrThrow(piglinEquipment),
                        ConstantValue.exactly(1f),
                        false,
                        Optional.empty(),
                    )
                )

                add(
                    TradeSet(
                        trades.getOrThrow(piglinFireResistencePotion),
                        ConstantValue.exactly(1f),
                        false,
                        Optional.empty(),
                    )
                )
            },
            EntityPredicate.Builder.entity().subPredicate(PiglinNeutralArmorEntityPredicate.INSTANCE).build(),
        )

        builder.add(
            WitcheryEntities.demon.builtInRegistryHolder(),
            MobMerchant.MobMerchantInfo(
                LateBound(
                    HolderSet.direct(
                        { it: TradeSet -> Holder.direct(it) },
                        TradeSet(
                            trades.getOrThrow(DEMON_ENCHANTED_BOOK),
                            UniformGenerator.between(4f, 6f),
                            true,
                            Optional.empty(),
                        ),
                        TradeSet(
                            trades.getOrThrow(DEMON_SPECTRAL_DUST),
                            BinomialDistributionGenerator.binomial(1, 0.25f),
                            false,
                            Optional.empty(),
                        ),
                        TradeSet(
                            trades.getOrThrow(DEMON_TONGUE_OF_DOG),
                            BinomialDistributionGenerator.binomial(1, 0.25f),
                            false,
                            Optional.empty(),
                        ),
                        TradeSet(
                            trades.getOrThrow(DEMON_REDSTONE_SOUP),
                            BinomialDistributionGenerator.binomial(1, 0.15f),
                            false,
                            Optional.empty(),
                        ),
                        TradeSet(
                            HolderSet.direct(trades.getOrThrow(DIAMOND_GHAST_TEAR)),
                            BinomialDistributionGenerator.binomial(1, 0.15f),
                            false,
                            Optional.empty(),
                        ),
                        TradeSet(
                            HolderSet.direct(trades.getOrThrow(DIAMOND_ENDER_PEARL)),
                            BinomialDistributionGenerator.binomial(1, 0.15f),
                            false,
                            Optional.empty(),
                        ),
                        TradeSet(
                            trades.getOrThrow(DEMON_HEART),
                            ConstantValue.exactly(1f),
                            false,
                            Optional.empty(),
                        ),
                    ),
                ),
                EntityPredicate.Builder.entity().build(),
                Optional.empty(),
            ),
            false,
        )
    }

    override fun getName() = "Mob Merchant Info"
}
