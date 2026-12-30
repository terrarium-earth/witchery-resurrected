package net.msrandom.witchery.data

import com.mojang.datafixers.util.Either
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.minecraft.util.random.Weight
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.CropBlock
import net.minecraft.world.level.block.StemBlock
import net.minecraft.world.level.block.SugarCaneBlock
import net.minecraft.world.level.block.VineBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.item.ItemMutandis
import net.msrandom.witchery.tags.LateBound
import net.neoforged.neoforge.common.data.DataMapProvider
import net.neoforged.neoforge.registries.holdersets.AndHolderSet
import net.neoforged.neoforge.registries.holdersets.NotHolderSet
import java.util.Optional
import java.util.concurrent.CompletableFuture

class MutandisMutationProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val blocks = provider.lookupOrThrow(Registries.BLOCK)

        val anyMutandis = HolderSet.direct(
            Item::builtInRegistryHolder,
            WitcheryIngredientItems.mutandis,
            WitcheryIngredientItems.mutandisExtremis,
        )

        val extremis = HolderSet.direct(WitcheryIngredientItems.mutandisExtremis.builtInRegistryHolder())

        val builder = builder(ItemMutandis.MutandisPlantMutation.DATA_MAP)

        fun mutate(
            block: Holder<Block>,
            state: Optional<BlockState>,
            items: HolderSet<Item>,
            blocks: Optional<HolderSet<Block>>,
            chance: Either<NumberProvider, Weight>,
        ) {
            builder.add(
                block,
                LateBound(
                    ItemMutandis.MutandisPlantMutation(
                        state,
                        Optional.empty(),
                        items,
                        blocks,
                        chance,
                    )
                ),
                false,
            )
        }

        fun state(state: BlockState, chance: Float) {
            mutate(
                state.blockHolder,
                Optional.of(state),
                anyMutandis,
                Optional.empty(),
                Either.left(ConstantValue.exactly(chance)),
            )
        }

        fun state(block: Block, chance: Float) {
            mutate(
                block.builtInRegistryHolder(),
                Optional.empty(),
                anyMutandis,
                Optional.empty(),
                Either.left(ConstantValue.exactly(chance))
            )
        }

        fun state(block: Block) {
            mutate(
                block.builtInRegistryHolder(),
                Optional.empty(),
                anyMutandis,
                Optional.empty(),
                Either.right(Weight.of(1)),
            )
        }

        fun extremis(state: BlockState, chance: Float) {
            mutate(
                state.blockHolder,
                Optional.of(state),
                extremis,
                Optional.empty(),
                Either.left(ConstantValue.exactly(chance))
            )
        }

        fun extremis(state: BlockState) {
            mutate(
                state.blockHolder,
                Optional.of(state),
                extremis,
                Optional.empty(),
                Either.right(Weight.of(1)),
            )
        }

        fun extremis(block: Block) {
            mutate(
                block.builtInRegistryHolder(),
                Optional.empty(),
                extremis,
                Optional.empty(),
                Either.right(Weight.of(1)),
            )
        }

        fun flowerPot(block: Block, chance: Float) {
            mutate(
                block.builtInRegistryHolder(),
                Optional.empty(),
                anyMutandis,
                Optional.of(
                    AndHolderSet(
                        blocks.getOrThrow(BlockTags.FLOWER_POTS),
                        NotHolderSet(null, HolderSet.direct(Blocks.FLOWER_POT.builtInRegistryHolder())),
                    )
                ),
                Either.left(ConstantValue.exactly(chance)),
            )
        }

        fun flowerPot(block: Block) {
            mutate(
                block.builtInRegistryHolder(),
                Optional.empty(),
                anyMutandis,
                Optional.of(
                    AndHolderSet(
                        blocks.getOrThrow(BlockTags.FLOWER_POTS),
                        NotHolderSet(null, HolderSet.direct(Blocks.FLOWER_POT.builtInRegistryHolder())),
                    )
                ),
                Either.right(Weight.of(1)),
            )
        }

        val highChance = 0.065f

        state(Blocks.OAK_SAPLING, highChance)
        state(Blocks.SPRUCE_SAPLING, highChance)
        state(Blocks.BIRCH_SAPLING, highChance)
        state(Blocks.JUNGLE_SAPLING, highChance)
        state(WitcheryWoodTypes.ROWAN.sapling, highChance)
        state(WitcheryWoodTypes.ALDER.sapling, highChance)
        state(WitcheryWoodTypes.HAWTHORN.sapling, highChance)

        state(WitcheryBlocks.EMBER_MOSS, highChance)
        state(WitcheryBlocks.SPANISH_MOSS.defaultBlockState().setValue(VineBlock.SOUTH, true), highChance)
        state(WitcheryBlocks.GLINT_WEED, highChance)

        state(Blocks.BROWN_MUSHROOM, highChance)
        state(Blocks.POPPY, highChance)

        state(Blocks.SHORT_GRASS)
        state(Blocks.LILY_PAD)
        state(Blocks.RED_MUSHROOM)
        state(Blocks.FERN)

        state(Blocks.DANDELION)
        state(Blocks.POPPY)
        state(Blocks.BLUE_ORCHID)
        state(Blocks.ALLIUM)
        state(Blocks.AZURE_BLUET)
        state(Blocks.RED_TULIP)
        state(Blocks.ORANGE_TULIP)
        state(Blocks.WHITE_TULIP)
        state(Blocks.PINK_TULIP)
        state(Blocks.OXEYE_DAISY)
        state(Blocks.CORNFLOWER)
        state(Blocks.LILY_OF_THE_VALLEY)
        state(Blocks.TORCHFLOWER)

        extremis(WitcheryBlocks.belladonnaCrop.defaultBlockState().setValue(BlockStateProperties.AGE_4, BlockStateProperties.MAX_AGE_4), highChance)
        extremis(WitcheryBlocks.mandrakeCrop.defaultBlockState().setValue(BlockStateProperties.AGE_4, BlockStateProperties.MAX_AGE_4), highChance)
        extremis(WitcheryBlocks.artichokeCrop.defaultBlockState().setValue(BlockStateProperties.AGE_4, BlockStateProperties.MAX_AGE_4), highChance)

        extremis(Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, BlockStateProperties.MAX_AGE_7))
        extremis(Blocks.POTATOES.defaultBlockState().setValue(CropBlock.AGE, BlockStateProperties.MAX_AGE_7))
        extremis(Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, BlockStateProperties.MAX_AGE_7))
        extremis(Blocks.SUGAR_CANE.defaultBlockState().setValue(SugarCaneBlock.AGE, BlockStateProperties.MAX_AGE_7))
        extremis(Blocks.PUMPKIN_STEM.defaultBlockState().setValue(StemBlock.AGE, BlockStateProperties.MAX_AGE_7))
        extremis(Blocks.MELON_STEM.defaultBlockState().setValue(StemBlock.AGE, BlockStateProperties.MAX_AGE_7))
        extremis(Blocks.CACTUS)
        extremis(Blocks.WITHER_ROSE)

        flowerPot(Blocks.POTTED_OAK_SAPLING, 0.1f)
        flowerPot(Blocks.POTTED_SPRUCE_SAPLING, 0.1f)
        flowerPot(Blocks.POTTED_BIRCH_SAPLING, 0.1f)
        flowerPot(Blocks.POTTED_POPPY, 0.1f)
        flowerPot(Blocks.POTTED_BROWN_MUSHROOM, 0.1f)

        flowerPot(Blocks.POTTED_JUNGLE_SAPLING)
        flowerPot(Blocks.POTTED_ACACIA_SAPLING)
        flowerPot(Blocks.POTTED_DARK_OAK_SAPLING)
        flowerPot(Blocks.POTTED_FERN)
        flowerPot(Blocks.POTTED_DANDELION)
        flowerPot(Blocks.POTTED_BLUE_ORCHID)
        flowerPot(Blocks.POTTED_ALLIUM)
        flowerPot(Blocks.POTTED_AZURE_BLUET)
        flowerPot(Blocks.POTTED_RED_TULIP)
        flowerPot(Blocks.POTTED_ORANGE_TULIP)
        flowerPot(Blocks.POTTED_WHITE_TULIP)
        flowerPot(Blocks.POTTED_PINK_TULIP)
        flowerPot(Blocks.POTTED_OXEYE_DAISY)
        flowerPot(Blocks.POTTED_CORNFLOWER)
        flowerPot(Blocks.POTTED_LILY_OF_THE_VALLEY)
        flowerPot(Blocks.POTTED_WITHER_ROSE)
        flowerPot(Blocks.POTTED_RED_MUSHROOM)
        flowerPot(Blocks.POTTED_CACTUS)
        flowerPot(Blocks.POTTED_DEAD_BUSH)
    }

    override fun getName() = "Mutandis Mutations"
}
