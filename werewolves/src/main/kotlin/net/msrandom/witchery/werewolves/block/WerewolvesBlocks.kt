package net.msrandom.witchery.werewolves.block

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemNameBlockItem
import net.minecraft.world.item.StandingAndWallBlockItem
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.werewolves.item.WerewolvesItems

object WerewolvesBlocks : BlockContentRegistrar(WitcheryWerewolves.MOD_ID) {
    @JvmStatic
    val beartrap by create(
        "beartrap",
        {
            BlockBeartrap(
                BlockBehaviour.Properties.of().noCollission().sound(SoundType.METAL).strength(5.0f, 10.0f)
                    .mapColor(MapColor.METAL),
                false
            )
        })

    @JvmStatic
    val wolftrap by create("wolftrap", { BlockBeartrap(BlockBehaviour.Properties.ofFullCopy(beartrap), true) })

    @JvmStatic
    val wolfAltar by create(
        "wolf_altar",
        {
            BlockWolfAltar(
                BlockBehaviour.Properties.of()
                    .strength(2.5f, 1000.0f)
                    .noOcclusion()
                    .sound(SoundType.STONE)
                    .mapColor(MapColor.STONE)
                    .pushReaction(PushReaction.IGNORE)
            )
        })

    @JvmStatic
    val wolfsbaneCrop by create(
        "wolfsbane",
        { BlockWolfsbaneCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)) },
        ::ItemNameBlockItem,
        itemName = "wolfsbane_seeds",
    )

    @JvmStatic
    val wolfHead: SkullBlock by create(
        "wolf_head",
        {
            SkullBlock(
                WolfHeadType.WOLF,
                BlockBehaviour.Properties.of().strength(1.0F).pushReaction(PushReaction.DESTROY),
            )
        },
        { block, properties -> StandingAndWallBlockItem(block, wallWolfHead, properties, Direction.DOWN) })

    @JvmStatic
    val wallWolfHead by create("wall_wolf_head", {
        WallSkullBlock(
            WolfHeadType.WOLF,
            BlockBehaviour.Properties.of().strength(1.0F).pushReaction(PushReaction.DESTROY).lootFrom(::wolfHead),
        )
    }, null)

    @JvmStatic
    val hellhoundHead: SkullBlock by create(
        "hellhound_head",
        {
            SkullBlock(
                WolfHeadType.HELLHOUND,
                BlockBehaviour.Properties.of().strength(1.0F).pushReaction(PushReaction.DESTROY),
            )
        },
        { block, properties -> StandingAndWallBlockItem(block, wallHellhoundHead, properties, Direction.DOWN) })

    @JvmStatic
    val wallHellhoundHead by create("wall_hellhound_head", {
        WallSkullBlock(
            WolfHeadType.HELLHOUND,
            BlockBehaviour.Properties.of().strength(1.0F).pushReaction(PushReaction.DESTROY).lootFrom(::hellhoundHead),
        )
    }, null)

    @JvmStatic
    val foxHead: SkullBlock by create(
        "fox_head",
        {
            SkullBlock(
                WolfHeadType.FOX,
                BlockBehaviour.Properties.of().strength(1.0F).pushReaction(PushReaction.DESTROY),
            )
        },
        { block, properties -> StandingAndWallBlockItem(block, wallFoxHead, properties, Direction.DOWN) })

    @JvmStatic
    val wallFoxHead by create("wall_fox_head", {
        WallSkullBlock(
            WolfHeadType.FOX,
            BlockBehaviour.Properties.of().strength(1.0F).pushReaction(PushReaction.DESTROY).lootFrom(::foxHead),
        )
    }, null)

    @JvmStatic
    val silverVat by create(
        "silver_vat",
        {
            BlockSilverVat(
                BlockBehaviour.Properties.of()
                    .strength(8.0f)
                    .sound(SoundType.METAL)
                    .mapColor(MapColor.METAL)
                    .noOcclusion()
            )
        })

    private fun <T : Block> create(
        name: String,
        supplier: () -> T,
        itemFunction: ((block: Block, properties: Item.Properties) -> BlockItem)? = ::BlockItem,
        itemName: String = name,
    ) =
        WitcheryBlocks.register(name, supplier, itemFunction, this, WerewolvesItems, itemName = itemName)
}
