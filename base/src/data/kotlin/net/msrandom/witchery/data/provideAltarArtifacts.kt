package net.msrandom.witchery.data

import net.minecraft.advancements.critereon.BlockPredicate
import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.CandleBlock
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.common.CandelabraLitCandlesNumberProvider
import net.msrandom.witchery.common.LevelBasedNumberProvider
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.items.WitcheryGeneralItems.arthana
import net.msrandom.witchery.resources.AltarArtifact
import net.msrandom.witchery.resources.AltarFactor
import net.msrandom.witchery.resources.ModificationType
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

open class AltarArtifactProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        fun addSkull(block: Block, modifier: Float) = addBlock(
            block,
            AltarArtifact(
                group = WitcheryResurrected.identifier("skull"),
                power = AltarFactor(ConstantValue.exactly(modifier)),
                recharge = AltarFactor(ConstantValue.exactly(modifier)),
            )
        )

        val candleGroup = WitcheryResurrected.identifier("candle")
        val chaliceGroup = BuiltInRegistries.BLOCK.getNonDefaultedKey(WitcheryBlocks.CHALICE)

        run {
            addBlock(
                Blocks.TORCH,
                AltarArtifact(group = candleGroup, recharge = AltarFactor(ConstantValue.exactly(1f)))
            )

            addBlock(
                Blocks.SOUL_TORCH,
                AltarArtifact(group = candleGroup, recharge = AltarFactor(ConstantValue.exactly(1.2f)))
            )

            addBlock(
                BlockTags.CANDLES,
                AltarArtifact(
                    group = candleGroup,
                    recharge = AltarFactor(ConstantValue.exactly(1.45f)),
                    predicate = BlockPredicate
                        .Builder
                        .block()
                        .setProperties(
                            StatePropertiesPredicate
                                .Builder
                                .properties()
                                .hasProperty(CandleBlock.LIT, true)
                        )
                        .build()
                ),
            )

            val candelabraArtifact = AltarArtifact(
                group = candleGroup,
                recharge = AltarFactor(
                    LevelBasedNumberProvider(
                        CandelabraLitCandlesNumberProvider,
                        ConstantValue.exactly(1.35f),
                        LevelBasedValue.lookup(listOf(
                            1.6f,
                            1.8f,
                            2f,
                        ), LevelBasedValue.constant(2f)),
                    ),
                ),
            )

            addBlock(WitcheryBlocks.CANDELABRA_3, candelabraArtifact)
            addBlock(WitcheryBlocks.CANDELABRA_5, candelabraArtifact)
            addBlock(WitcheryBlocks.CANDELABRA_7, candelabraArtifact)
            addBlock(WitcheryBlocks.CANDELABRA_9, candelabraArtifact)
        }

        addItem(arthana, AltarArtifact(range = AltarFactor(ConstantValue.exactly(1f))))

        addBlock(WitcheryBlocks.CHALICE, AltarArtifact(group = chaliceGroup, power = AltarFactor(ConstantValue.exactly(1f))))
        addBlock(WitcheryBlocks.FULL_CHALICE, AltarArtifact(group = chaliceGroup, power = AltarFactor(ConstantValue.exactly(2f))))

        addSkull(Blocks.SKELETON_SKULL, 1f)
        addSkull(Blocks.WITHER_SKELETON_SKULL, 2f)
        addSkull(Blocks.PLAYER_HEAD, 3f)
    }

    fun addItem(item: Item, artifact: AltarArtifact) {
        builder(AltarArtifact.ITEM_DATA_MAP).add(item.builtInRegistryHolder(), artifact, false)
    }

    fun addItem(tag: TagKey<Item>, artifact: AltarArtifact) {
        builder(AltarArtifact.ITEM_DATA_MAP).add(tag, artifact, false)
    }

    fun addBlock(block: Block, artifact: AltarArtifact) {
        builder(AltarArtifact.BLOCK_DATA_MAP).add(block.builtInRegistryHolder(), artifact, false)
    }

    fun addBlock(tag: TagKey<Block>, artifact: AltarArtifact) {
        builder(AltarArtifact.BLOCK_DATA_MAP).add(tag, artifact, false)
    }

    override fun getName() = "Altar Artifacts"
}
