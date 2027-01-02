package net.msrandom.witchery.mutations.block

import net.msrandom.witchery.mutations.WitcheryMutations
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
import net.msrandom.witchery.block.BlockWitchCrop
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.mutations.item.CritterSnareItem
import net.msrandom.witchery.mutations.item.MutationItems
import net.msrandom.witchery.util.getValue

object MutationBlocks : BlockContentRegistrar(WitcheryMutations.MOD_ID) {
    @JvmStatic
    val critterSnare by create<Block>("critter_snare", {
        BlockCritterSnare(
            BlockBehaviour.Properties.of()
                .sound(SoundType.GRASS)
                .noCollission()
        )
    }, ::CritterSnareItem)

    // TODO Materials

    @JvmStatic
    val grassper by create("grassper", {
        BlockGrassper(
            BlockBehaviour.Properties
                .of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.DESTROY)
        )
    })

    @JvmStatic
    val leechChest by create(
        "leech_chest",
        {
            BlockLeechChest(
                BlockBehaviour.Properties
                    .of()
                    .mapColor(MapColor.PLANT)
                    .strength(25f, 1000f)
                    .requiresCorrectToolForDrops()
            )
        })

    @JvmStatic
    val bloodPoppy by create(
        "blood_poppy",
        {
            BlockBloodPoppy(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(PushReaction.DESTROY)
                    .requiresCorrectToolForDrops()
            )
        })

    private fun <T : Block> create(
        name: String,
        block: () -> T,
        item: ((Block, Item.Properties) -> BlockItem)? = ::BlockItem,
        itemName: String = name
    ) =
        WitcheryBlocks.register(name, block, item, this, MutationItems, itemName = itemName)
}
