package net.msrandom.witchery.extensions

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Unit
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.item.trading.Merchant
import net.minecraft.world.item.trading.MerchantOffer
import net.minecraft.world.item.trading.MerchantOffers
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.trade.TradeCost
import net.msrandom.witchery.entity.trade.TradeSet
import net.msrandom.witchery.entity.trade.VillagerTrade
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.mixin.AmbientSoundAccessor
import net.msrandom.witchery.tags.LateBindable
import net.msrandom.witchery.tags.LateBound
import net.msrandom.witchery.world.loot.functions.SetTradeCostFunction
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.Optional

class MobMerchant(private val mob: Mob) : Merchant {
    private var customer: Player? = null

    private fun populateList(): MerchantOffers {
        val offers = MerchantOffers()

        val tradeData = mob.type.builtInRegistryHolder().getData(MobMerchantInfo.DATA_MAP) ?: return offers

        tradeData.addOffers(mob, mob.level() as ServerLevel, offers)

        WitcheryDataExtensions.mobMerchantOffers[mob] = offers

        return offers
    }

    fun playIntro() {
        repeat(3) {
            mob.playAmbientSound()
        }
    }

    override fun getTradingPlayer() = customer

    override fun setTradingPlayer(player: Player?) {
        customer = player
    }

    override fun getOffers(): MerchantOffers {
        val offers = WitcheryDataExtensions.mobMerchantOffers[mob]

        if (offers.isNotEmpty()) {
            return offers
        }

        return populateList()
    }

    override fun notifyTrade(recipe: MerchantOffer) {
        if (mob.isAlive && !mob.level().isClientSide) {
            recipe.increaseUses()
        }
    }

    override fun notifyTradeUpdated(stack: ItemStack) = mob.playAmbientSound()
    override fun isClientSide() = mob.level().isClientSide
    override fun getVillagerXp() = 0

    override fun overrideXp(experience: Int) {}

    override fun showProgressBar() = false

    // TODO Fallback sound?
    override fun getNotifyTradeSound() = (mob as AmbientSoundAccessor).callGetAmbientSound()

    override fun overrideOffers(offers: MerchantOffers) {
        WitcheryDataExtensions.mobMerchantOffers[mob] = offers
    }

    data class MobMerchantInfo(
        val tradeSets: LateBound<HolderSet<TradeSet>>,
        val traderRequirement: EntityPredicate,
        val tradingItem: Optional<HolderSet<Item>>,
    ): LateBindable<EntityType<*>> {
        fun addOffers(
            mob: Mob,
            level: ServerLevel,
            offers: MerchantOffers,
        ) {
            val tradeSets = tradeSets.value ?: return

            for (set in tradeSets) {
                addOffersFromTradeSet(mob, level, offers, set)
            }
        }

        private fun addOffersFromTradeSet(
            mob: Mob,
            level: ServerLevel,
            offers: MerchantOffers,
            tradeSet: Holder<TradeSet>,
        ) {
            val tradeSet = tradeSet.value()

            val lootContext = LootContext.Builder(
                LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, mob.position())
                    .withParameter(LootContextParams.THIS_ENTITY, mob)
                    .withParameter(VillagerTrade.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                    .create(VillagerTrade.VILLAGER_TRADE)
            ).create(tradeSet.randomSequence())

            val numberOfOffers = tradeSet.calculateNumberOfTrades(lootContext)

            if (tradeSet.allowDuplicates()) {
                addOffersFromItemListings(lootContext, offers, tradeSet.trades(), numberOfOffers)
            } else {
                addOffersFromItemListingsWithoutDuplicates(lootContext, offers, tradeSet.trades(), numberOfOffers)
            }
        }

        private fun addOffersFromItemListings(
            lootContext: LootContext,
            output: MerchantOffers,
            potentialOffers: HolderSet<VillagerTrade>,
            numberOfOffers: Int,
        ) {
            val potentialOffersList = potentialOffers.toMutableList()
            var offersFound = 0

            while (offersFound < numberOfOffers && potentialOffersList.isNotEmpty()) {
                val roll = lootContext.random.nextInt(potentialOffersList.size)
                val villagerTrade = potentialOffersList[roll]
                val offer = villagerTrade.value().getOffer(lootContext)

                if (offer == null) {
                    potentialOffersList.removeAt(roll)
                } else {
                    output.add(offer)
                    ++offersFound
                }
            }
        }

        private fun addOffersFromItemListingsWithoutDuplicates(
            lootContext: LootContext,
            merchantOffers: MerchantOffers,
            potentialOffers: HolderSet<VillagerTrade>,
            numberOfOffers: Int,
        ) {
            val leftoverOffers = potentialOffers.toMutableList()
            var offersFound = 0

            while (offersFound < numberOfOffers && leftoverOffers.isNotEmpty()) {
                val villagerTrade = leftoverOffers.removeAt(lootContext.random.nextInt(leftoverOffers.size))
                val offer = villagerTrade.value().getOffer(lootContext)

                if (offer != null) {
                    merchantOffers.add(offer)
                    ++offersFound
                }
            }
        }

        override fun <E : EntityType<*>> bind(entry: Holder.Reference<E>, dataMap: DataMapType<E, *>) {
            tradeSets.bind(entry, dataMap)
        }

        companion object {
            @JvmField
            val CODEC: Codec<MobMerchantInfo> = RecordCodecBuilder.create {
                it.group(
                    LateBound.codec(RegistryCodecs.homogeneousList(TradeSet.REGISTRY, TradeSet.CODEC)).fieldOf("trade_sets").forGetter(MobMerchantInfo::tradeSets),
                    EntityPredicate.CODEC.optionalFieldOf("trader", EntityPredicate.Builder.entity().build()).forGetter(MobMerchantInfo::traderRequirement),
                    RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("trading_item").forGetter(MobMerchantInfo::tradingItem),
                ).apply(it, ::MobMerchantInfo)
            }

            @JvmField
            val DATA_MAP: DataMapType<EntityType<*>, MobMerchantInfo> = DataMapType.builder(
                WitcheryResurrected.identifier("mob_merchant"),
                Registries.ENTITY_TYPE,
                CODEC,
            ).build()
        }
    }

    companion object {
        fun AnimalTrade(
            price: ItemLike,
            gives: ItemStack,
            baseCount: Int,
            costMultiplier: Int = 1,
        ) = VillagerTrade.Builder(
            TradeCost(price, 0),
            gives,
            UniformGenerator.between(1f, 2f),
            ConstantValue.exactly(1f),
            ConstantValue.exactly(0.2f),
        )
            .addModifier(
                SetItemCountFunction.setCount(
                    UniformGenerator.between(
                        baseCount.toFloat(),
                        baseCount + gives.count - 1f
                    )
                )
            )
            .addModifier {
                SetTradeCostFunction(
                    emptyList(),
                    LevelBasedValue.perLevel(2f * costMultiplier, 1f * costMultiplier + 1),
                    LevelBasedValue.perLevel(4f * costMultiplier, 2f * costMultiplier + 1),
                )
            }
    }
}
