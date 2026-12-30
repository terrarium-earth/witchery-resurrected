package net.msrandom.witchery.vampires.block

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.world.item.BedItem
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemNameBlockItem
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.makeColorMap
import net.msrandom.witchery.vampires.item.VampireItems

object VampireBlocks : BlockContentRegistrar(WitcheryVampires.MOD_ID) {
    @JvmStatic
    val sunCollector by create("sun_collector", {
        BlockSunCollector(
            BlockBehaviour.Properties
                .of()
                .strength(3.5f)
                .sound(SoundType.METAL)
                .noOcclusion()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
        )
    })

    @JvmStatic
    val bloodCrucible by create(
        "blood_crucible",
        {
            BlockBloodCrucible(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .noOcclusion()
                    .strength(2.5f, 1000f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
            )
        })

    @JvmStatic
    val garlic by create(
        "garlics",
        { BlockGarlicCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)) },
        ::ItemNameBlockItem,
        itemName = "garlic"
    )

    @JvmStatic
    val garlicGarland by create(
        "garlic_garland",
        {
            BlockGarlicGarland(
                BlockBehaviour.Properties
                    .of()
                    .strength(0.2f)
                    .noCollission()
                    .pushReaction(PushReaction.DESTROY)
            )
        })

    @JvmStatic
    val bloodedWool by create("blood_stained_wool", { Block(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL)) })

    @JvmField
    val COFFINS = makeColorMap {
        create(
            "${it.serializedName}_coffin",
            { BlockCoffin(it, BlockBehaviour.Properties.of().strength(1f)) },
            ::BedItem
        )
    }

    private fun <T : Block> create(
        name: String,
        supplier: () -> T,
        itemFunction: ((block: Block, properties: Item.Properties) -> BlockItem)? = ::BlockItem,
        itemName: String = name,
    ) =
        WitcheryBlocks.register(name, supplier, itemFunction, this, VampireItems, itemName)
}
