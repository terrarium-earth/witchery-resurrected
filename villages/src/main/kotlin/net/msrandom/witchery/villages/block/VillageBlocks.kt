package net.msrandom.witchery.villages.block

import net.msrandom.witchery.villages.WitcheryVillages
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.init.PERPETUAL_ICE_SET
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.neoforged.neoforge.registries.DeferredBlock

object VillageBlocks : BlockContentRegistrar(WitcheryVillages.MOD_ID) {
    val itemRegistrar = ItemContentRegistrar(WitcheryVillages.MOD_ID)

    private val stockadesImpl: Map<BlockSetType, DeferredBlock<BlockStockade>> = buildMap {
        val sets = listOf(
            Triple(BlockSetType.OAK, Blocks::OAK_LOG, MapColor.PODZOL),
            Triple(BlockSetType.SPRUCE, Blocks::SPRUCE_LOG, MapColor.COLOR_BROWN),
            Triple(BlockSetType.BIRCH, Blocks::BIRCH_LOG, MapColor.QUARTZ),
            Triple(BlockSetType.ACACIA, Blocks::ACACIA_LOG, MapColor.COLOR_ORANGE),
            Triple(BlockSetType.CHERRY, Blocks::CHERRY_LOG, MapColor.TERRACOTTA_GRAY),
            Triple(BlockSetType.JUNGLE, Blocks::JUNGLE_LOG, MapColor.PODZOL),
            Triple(BlockSetType.DARK_OAK, Blocks::DARK_OAK_LOG, MapColor.COLOR_BROWN),
            Triple(BlockSetType.CRIMSON, Blocks::CRIMSON_STEM, MapColor.CRIMSON_STEM),
            Triple(BlockSetType.WARPED, Blocks::WARPED_STEM, MapColor.WARPED_STEM),
            Triple(BlockSetType.MANGROVE, Blocks::MANGROVE_LOG, MapColor.PODZOL),
            Triple(BlockSetType.BAMBOO, Blocks::BAMBOO_BLOCK, MapColor.PLANT),
            Triple(WitcheryWoodTypes.ROWAN.blockSetType, WitcheryWoodTypes.ROWAN::log, MapColor.WOOD),
            Triple(WitcheryWoodTypes.ALDER.blockSetType, WitcheryWoodTypes.ALDER::log, MapColor.WOOD),
            Triple(WitcheryWoodTypes.HAWTHORN.blockSetType, WitcheryWoodTypes.HAWTHORN::log, MapColor.WOOD),
            Triple(PERPETUAL_ICE_SET, Blocks::ICE, MapColor.ICE),
        )

        for ((type, base, mapColor) in sets) {
            val path = ResourceLocation.parse(type.name).path

            this[type] = create("${path}_stockade", {
                BlockStockade(
                    type,
                    base,
                    BlockBehaviour.Properties
                        .of()
                        .sound(type.soundType())
                        .noOcclusion()
                        .strength(25f)
                        .explosionResistance(20f)
                        .mapColor(mapColor)
                        .pushReaction(PushReaction.IGNORE)
                )
            })
        }
    }

    @JvmStatic
    val stockades
        get() = stockadesImpl.mapValues { (_, value) -> value.get() }

    private fun <T : Block> create(
        name: String,
        block: () -> T,
        item: ((Block, Item.Properties) -> BlockItem)? = ::BlockItem,
    ) =
        WitcheryBlocks.register(name, block, item, this, itemRegistrar)
}
