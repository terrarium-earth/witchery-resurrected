package net.msrandom.witchery.data.loot

import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.data.loot.packs.VanillaBlockLoot
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.msrandom.witchery.block.wood.BlockRowanDoor
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.world.loot.conditions.HasLocationBindingCondition

class WitcheryBlockLootSubProvider(registries: HolderLookup.Provider) :
    BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val fortune = enchantments.getOrThrow(Enchantments.FORTUNE)

        add(
            WitcheryBlocks.artichokeCrop,
            createCropDrops(
                WitcheryBlocks.artichokeCrop,
                WitcheryIngredientItems.ARTICHOKE,
                WitcheryBlocks.artichokeCrop.asItem(),
                LootItemBlockStatePropertyCondition.hasBlockStateProperties(WitcheryBlocks.artichokeCrop)
                    .setProperties(
                        StatePropertiesPredicate.Builder.properties().hasProperty(
                            BlockStateProperties.AGE_4,
                            BlockStateProperties.MAX_AGE_4
                        )
                    )
            ),
        )

        add(
            WitcheryBlocks.belladonnaCrop,
            createCropDrops(
                WitcheryBlocks.belladonnaCrop,
                WitcheryIngredientItems.BELLADONNA,
                WitcheryBlocks.belladonnaCrop.asItem(),
                LootItemBlockStatePropertyCondition.hasBlockStateProperties(WitcheryBlocks.belladonnaCrop)
                    .setProperties(
                        StatePropertiesPredicate.Builder.properties().hasProperty(
                            BlockStateProperties.AGE_4,
                            BlockStateProperties.MAX_AGE_4
                        )
                    )
            ),
        )

        add(
            WitcheryBlocks.mandrakeCrop,
            createCropDrops(
                WitcheryBlocks.mandrakeCrop,
                WitcheryIngredientItems.MANDRAKE_ROOT,
                WitcheryBlocks.mandrakeCrop.asItem(),
                LootItemBlockStatePropertyCondition.hasBlockStateProperties(WitcheryBlocks.mandrakeCrop)
                    .setProperties(
                        StatePropertiesPredicate.Builder.properties().hasProperty(
                            BlockStateProperties.AGE_4,
                            BlockStateProperties.MAX_AGE_4
                        )
                    )
            ),
        )

        val snowbellMaxAge =
            LootItemBlockStatePropertyCondition.hasBlockStateProperties(WitcheryBlocks.snowbellCrop)
                .setProperties(
                    StatePropertiesPredicate.Builder.properties()
                        .hasProperty(BlockStateProperties.AGE_4, BlockStateProperties.MAX_AGE_4)
                )

        add(
            WitcheryBlocks.snowbellCrop,
            createCropDrops(
                WitcheryBlocks.snowbellCrop,
                Items.SNOWBALL,
                WitcheryBlocks.snowbellCrop.asItem(),
                snowbellMaxAge,
            ).withPool(
                LootPool.lootPool().add(LootItem.lootTableItem(WitcheryIngredientItems.icyNeedle))
                    .`when`(LootItemRandomChanceCondition.randomChance(0.2f))
                    .`when`(snowbellMaxAge)
            ),
        )

        add(
            WitcheryWoodTypes.ROWAN.leaves,
            createLeavesDrops(
                WitcheryWoodTypes.ROWAN.leaves,
                WitcheryWoodTypes.ROWAN.sapling,
                *NORMAL_LEAVES_SAPLING_CHANCES,
            )
                .withPool(
                    LootPool.lootPool()
                        .`when`(doesNotHaveShearsOrSilkTouch())
                        .add(
                            applyExplosionCondition(
                                WitcheryWoodTypes.ROWAN.leaves,
                                LootItem.lootTableItem(WitcheryIngredientItems.ROWAN_BERRIES)
                            ).`when`(
                                BonusLevelTableCondition.bonusLevelFlatChance(
                                    fortune,
                                    0.005F,
                                    0.0055555557F,
                                    0.00625F,
                                    0.008333334F,
                                    0.025F
                                )
                            )
                        )
                )
        )

        add(
            WitcheryWoodTypes.ALDER.leaves,
            createLeavesDrops(
                WitcheryWoodTypes.ALDER.leaves,
                WitcheryWoodTypes.ALDER.sapling,
                *NORMAL_LEAVES_SAPLING_CHANCES,
            )
        )

        add(
            WitcheryWoodTypes.HAWTHORN.leaves,
            createLeavesDrops(
                WitcheryWoodTypes.HAWTHORN.leaves,
                WitcheryWoodTypes.HAWTHORN.sapling,
                *VanillaBlockLoot.JUNGLE_LEAVES_SAPLING_CHANGES,
            )
        )

        val rowanDoorCondition = LootItemBlockStatePropertyCondition.hasBlockStateProperties(WitcheryBlocks.ROWAN_DOOR)
            .setProperties(
                StatePropertiesPredicate.Builder.properties()
                    .hasProperty(DoorBlock.HALF, DoubleBlockHalf.LOWER)
            )

        add(
            WitcheryBlocks.ROWAN_DOOR,
            LootTable.lootTable()
                .withPool(
                    applyExplosionCondition(
                        WitcheryBlocks.ROWAN_DOOR,
                        LootPool.lootPool()
                            .`when`(rowanDoorCondition)
                            .add(
                                LootItem
                                    .lootTableItem(WitcheryBlocks.ROWAN_DOOR)
                                    .`when` {
                                        HasLocationBindingCondition(BlockRowanDoor.keyPredicate)
                                    }
                                    .otherwise(
                                        LootItem.lootTableItem(Items.STICK).apply(
                                            SetItemCountFunction.setCount(
                                                ConstantValue(8f)
                                            )
                                        )
                                    )
                            )
                    )
                )
        )

        add(WitcheryBlocks.ALDER_DOOR, createDoorTable(WitcheryBlocks.ALDER_DOOR))

        add(WitcheryBlocks.DISGUISED_ALDER_DOOR, LootTable.lootTable()
            .withPool(
                applyExplosionCondition(
                    WitcheryBlocks.ALDER_DOOR,
                    LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0f))
                        .add(
                            LootItem.lootTableItem(WitcheryBlocks.ALDER_DOOR)
                                .`when`(
                                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(WitcheryBlocks.DISGUISED_ALDER_DOOR)
                                        .setProperties(
                                            StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                                        )
                                )
                                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY).include(WitcheryComponents.itemBinding))
                        )
                )
            ))

        add(WitcheryBlocks.hawthornDoor, createDoorTable(WitcheryBlocks.hawthornDoor))

        for (woodType in arrayOf(WitcheryWoodTypes.ROWAN, WitcheryWoodTypes.ALDER, WitcheryWoodTypes.HAWTHORN)) {
            dropSelf(woodType.sapling)
            dropSelf(woodType.planks)
            dropSelf(woodType.log)
            dropSelf(woodType.wood)
            dropSelf(woodType.strippedLog)
            dropSelf(woodType.strippedWood)
            dropSelf(woodType.stairs)
            add(woodType.slab, createSlabItemTable(woodType.slab))
            dropSelf(woodType.button)
            dropSelf(woodType.fence)
            dropSelf(woodType.fenceGate)
            dropSelf(woodType.trapdoor)
            dropSelf(woodType.pressurePlate)
            dropSelf(woodType.pottedSapling)
            dropSelf(woodType.sign)
            dropSelf(woodType.hangingSign)
        }

        dropSelf(WitcheryBlocks.ALTAR)
        dropSelf(WitcheryBlocks.KETTLE)
        add(WitcheryBlocks.WITCHES_OVEN, createNameableBlockEntityTable(WitcheryBlocks.WITCHES_OVEN))
        add(WitcheryBlocks.DISTILLERY, createNameableBlockEntityTable(WitcheryBlocks.DISTILLERY))
        add(WitcheryBlocks.DISTILLERY, createNameableBlockEntityTable(WitcheryBlocks.DISTILLERY))
        dropSelf(WitcheryBlocks.FUME_FUNNEL)
        dropSelf(WitcheryBlocks.FILTERED_FUME_FUNNEL)

        dropSelf(WitcheryBlocks.DEMON_HEART)
        dropSelf(WitcheryBlocks.STATUE_GODDESS)
        dropSelf(WitcheryBlocks.OCCLUDED_SUMMONS_STATUE)
        dropSelf(WitcheryBlocks.BROKEN_CURSES_STATUE)
        dropSelf(WitcheryBlocks.VOID_BRAMBLE)
        dropSelf(WitcheryBlocks.ENDER_BRAMBLE)
        dropSelf(WitcheryBlocks.WILD_BRAMBLE)
        dropSelf(WitcheryBlocks.GLINT_WEED)
        dropSelf(WitcheryBlocks.EMBER_MOSS)

        dropSelf(WitcheryBlocks.CANDELABRA_3)
        dropSelf(WitcheryBlocks.CANDELABRA_5)
        dropSelf(WitcheryBlocks.CANDELABRA_7)
        dropSelf(WitcheryBlocks.CANDELABRA_9)

        dropSelf(WitcheryBlocks.POPPET_SHELF)
        dropSelf(WitcheryBlocks.SPANISH_MOSS)
        dropSelf(WitcheryBlocks.LEAPING_LILY)
        dropSelf(WitcheryBlocks.WICKER_BUNDLE)
        dropSelf(WitcheryBlocks.BLOODIED_WICKER_BUNDLE)

        add(WitcheryBlocks.GLYPH_RITUAL, noDrop())
        add(WitcheryBlocks.GLYPH_OTHERWHERE, noDrop())
        add(WitcheryBlocks.GLYPH_INFERNAL, noDrop())
        add(WitcheryBlocks.HEART_GLYPH, noDrop())

        dropSelf(WitcheryBlocks.CHALICE)
        dropSelf(WitcheryBlocks.FULL_CHALICE)

        dropSelf(WitcheryBlocks.fluidCauldron)
    }

    override fun getKnownBlocks() =
        WitcheryBlocks.entries + WitcheryWoodTypes.blockRegistrar.entries
}
