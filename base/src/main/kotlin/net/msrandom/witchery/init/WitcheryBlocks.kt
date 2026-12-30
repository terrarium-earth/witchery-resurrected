package net.msrandom.witchery.init

import net.minecraft.ChatFormatting
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.*
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.*
import net.msrandom.witchery.block.wood.BlockAlderDoor
import net.msrandom.witchery.block.wood.BlockHawthornDoor
import net.msrandom.witchery.block.wood.BlockRowanDoor
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.item.AlderDoorItem
import net.msrandom.witchery.item.ItemChalk
import net.msrandom.witchery.item.ItemDemonHeart
import net.msrandom.witchery.item.ItemRowanDoor
import net.neoforged.neoforge.registries.DeferredBlock

@JvmField
val PERPETUAL_ICE_SET: BlockSetType = BlockSetType.register(
    BlockSetType(
        "ice",
        true,
        true,
        true,
        BlockSetType.PressurePlateSensitivity.MOBS,
        SoundType.GLASS,
        SoundEvents.WOODEN_DOOR_CLOSE,
        SoundEvents.WOODEN_DOOR_OPEN,
        SoundEvents.WOODEN_TRAPDOOR_CLOSE,
        SoundEvents.WOODEN_TRAPDOOR_OPEN,
        SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF,
        SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON,
        SoundEvents.WOODEN_BUTTON_CLICK_OFF,
        SoundEvents.WOODEN_BUTTON_CLICK_ON,
    )
)

object WitcheryBlocks : BlockContentRegistrar(WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val belladonnaCrop by register(
        "belladonna",
        { BlockWitchCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)) },
        ::ItemNameBlockItem,
        itemName = "belladonna_seeds",
    )

    @JvmStatic
    val mandrakeCrop by register(
        "mandrake",
        { BlockMandrakeCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)) },
        ::ItemNameBlockItem,
        itemName = "mandrake_seeds",
    )

    @JvmStatic
    val artichokeCrop by register(
        "water_artichoke",
        { BlockArtichokeCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)) },
        { block, properties ->
            object : PlaceOnWaterBlockItem(block, properties) {
                override fun getDescriptionId() = getOrCreateDescriptionId()
            }
        },
        itemName = "water_artichoke_seeds",
    )

    @JvmStatic
    val snowbellCrop by register(
        "snowbell",
        { BlockWitchCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)) },
        ::ItemNameBlockItem,
        itemName = "snowbell_seeds",
    )

    @JvmStatic
    val WILD_BRAMBLE by register(
        "wild_bramble",
        {
            BlockWildBramble(
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY)
                    .noCollission().strength(20.0f, 1000.0f)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val ENDER_BRAMBLE by
    register(
        "ender_bramble", { BlockEnderBramble(BlockBehaviour.Properties.ofFullCopy(WILD_BRAMBLE)) },
        ::BlockItem
    )

    @JvmStatic
    val VOID_BRAMBLE by register(
        "void_bramble",
        {
            BlockVoidBramble(
                BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).pushReaction(PushReaction.DESTROY)
                    .noCollission().strength(-1.0f, 1000.0f).lightLevel { 1 })
        }, ::BlockItem
    )

    @JvmStatic
    val GLINT_WEED by register(
        "glint_weed",
        {
            BlockGlintWeed(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .pushReaction(PushReaction.DESTROY)
                    .randomTicks()
                    .instabreak()
                    .noCollission()
                    .sound(SoundType.GRASS)
                    .lightLevel { 14 }
            )
        },
        ::BlockItem
    )

    @JvmStatic
    val SPANISH_MOSS by
    register(
        "spanish_moss", {
            BlockSpanishMoss(
                BlockBehaviour.Properties
                    .ofFullCopy(Blocks.VINE)
                    .requiresCorrectToolForDrops()
            )
        },
        ::BlockItem
    )

    @JvmStatic
    val LEAPING_LILY by register(
        "leaping_lily",
        { BlockLeapingLily(BlockBehaviour.Properties.ofFullCopy(Blocks.LILY_PAD).lightLevel { 5 }) },
        ::PlaceOnWaterBlockItem
    )

    @JvmStatic
    val EMBER_MOSS by register(
        "ember_moss",
        {
            BlockEmberMoss(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .pushReaction(PushReaction.DESTROY)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noCollission()
                    .lightLevel { 5 }
                    .requiresCorrectToolForDrops()
            )
        }, ::BlockItem
    )

    @JvmStatic
    val DEMON_HEART by register(
        "demon_heart",
        {
            BlockDemonHeart(
                false,
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .noCollission()
                    .lightLevel { 2 }
                    .strength(1f)
                    .sound(SoundType.GRAVEL)
            )
        }, { block, properties ->
            ItemDemonHeart(
                block, properties.rarity(
                    Rarity.RARE
                )
            )
        })

    @JvmStatic
    val WALL_DEMON_HEART by register(
        "wall_demon_heart",
        {
            BlockDemonHeart(
                true, BlockBehaviour.Properties
                    .ofFullCopy(DEMON_HEART)
                    .lootFrom(::DEMON_HEART)
            )
        },
        null,
    )

    @JvmStatic
    val ROWAN_DOOR by register(
        "rowan_door",
        {
            BlockRowanDoor(
                WitcheryWoodTypes.ROWAN.blockSetType,
                BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR).strength(5f)
            )
        },
        ::ItemRowanDoor,
    )

    @JvmStatic
    val ALDER_DOOR by register(
        "alder_door",
        {
            BlockAlderDoor(
                WitcheryWoodTypes.ALDER.blockSetType,
                false,
                BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
            )
        },
        { block, properties -> AlderDoorItem(block, ::DISGUISED_ALDER_DOOR, properties) },
    )

    @JvmStatic
    val DISGUISED_ALDER_DOOR by register(
        "disguised_alder_door",
        {
            BlockAlderDoor(
                WitcheryWoodTypes.ALDER.blockSetType,
                true,
                BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
            )
        },
        null,
    )

    @JvmStatic
    val hawthornDoor by register(
        "hawthorn_door",
        {
            BlockHawthornDoor(
                WitcheryWoodTypes.HAWTHORN.blockSetType,
                BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
            )
        },
        ::DoubleHighBlockItem
    )

    @JvmStatic
    val CHALICE by register(
        "chalice",
        {
            BlockChalice(
                false,
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).pushReaction(PushReaction.BLOCK).strength(3f)
                    .sound(SoundType.METAL)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val FULL_CHALICE by register(
        "full_chalice",
        { BlockChalice(true, BlockBehaviour.Properties.ofFullCopy(CHALICE)) },
        ::BlockItem
    )

    private val candelabraProperties =
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .pushReaction(PushReaction.BLOCK)
            .strength(2f)
            .sound(SoundType.METAL)
            .dynamicShape()
            .noOcclusion()

    @JvmStatic
    val CANDELABRA_3 by register(
        "candelabra_3",
        {
            AxisBlockCandelabra(candelabraProperties, 3)
        },
        registrar = this,
    )

    @JvmStatic
    val CANDELABRA_5 by register(
        "candelabra_5",
        {
            BlockCandelabra(candelabraProperties, 5)
        },
        registrar = this,
    )

    @JvmStatic
    val CANDELABRA_7 by register(
        "candelabra_7",
        {
            AxisBlockCandelabra(candelabraProperties, 7)
        },
        registrar = this,
    )

    @JvmStatic
    val CANDELABRA_9 by register(
        "candelabra_9",
        {
            BlockCandelabra(candelabraProperties, 9)
        },
        registrar = this,
    )

    @JvmStatic
    val PLACED_ITEM by
    register(
        "placed_item",
        {
            BlockPlacedItem(
                BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).noLootTable().sound(SoundType.METAL)
            )
        },
        null
    )

    @JvmStatic
    val WICKER_BUNDLE by register(
        "wicker_bundle",
        {
            BlockWickerBundle(
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).ignitedByLava().strength(0.5f)
                    .sound(SoundType.GRASS)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val BLOODIED_WICKER_BUNDLE by register(
        "bloodied_wicker_bundle",
        {
            BlockWickerBundle(
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).ignitedByLava().strength(0.5f)
                    .sound(SoundType.GRASS)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val STATUE_GODDESS by register(
        "statue_of_the_goddess",
        {
            BlockStatueGoddess(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.5f, 1000f)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .pushReaction(PushReaction.IGNORE)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val barrier by register(
        "barrier", {
            BlockBarrier(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(-1f, 1000f)
                    .noOcclusion()
                    .noLootTable()
                    .isValidSpawn(Blocks::never)
                    .isSuffocating { _, _, _ -> false }
            )
        },
        null
    )

    @JvmStatic
    val ALTAR by register(
        "altar", { BlockAltar(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2f).noOcclusion()) },
        ::BlockItem,
    )

    @JvmStatic
    val creativeAltar by register(
        "creative_altar",
        {
            Block(
                BlockBehaviour.Properties
                    .of()
                    .mapColor(MapColor.STONE)
                    .strength(2f)
                    .noOcclusion()
                    .noLootTable()
            )
        },
        ::BlockItem,
    )

    @JvmStatic
    val KETTLE by register(
        "kettle",
        {
            BlockKettle(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).pushReaction(PushReaction.BLOCK).strength(2f)
                    .noOcclusion().sound(SoundType.METAL)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val POPPET_SHELF by register(
        "poppet_shelf",
        {
            BlockPoppetShelf(
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5f).sound(SoundType.STONE)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val WITCHES_OVEN by register(
        "witches_oven",
        {
            BlockWitchesOven(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noOcclusion().strength(3.5f)
                    .sound(SoundType.METAL)
                    .lightLevel { if (it.getValue(BlockStateProperties.LIT)) 13 else 0 })
        }, ::BlockItem
    )

    @JvmStatic
    val FUME_FUNNEL by register(
        "fume_funnel",
        {
            BlockFumeFunnel(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noOcclusion().strength(3.5f)
                    .sound(SoundType.METAL)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val FILTERED_FUME_FUNNEL by register(
        "filtered_fume_funnel",
        {
            BlockFumeFunnel(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noOcclusion().strength(3.5f)
                    .sound(SoundType.METAL)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val DISTILLERY by register(
        "distillery",
        {
            BlockDistillery(
                BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noOcclusion().strength(3.5f)
                    .sound(SoundType.METAL)
                    .lightLevel { if (it.getValue(BlockStateProperties.LIT)) 5 else 0 })
        }, ::BlockItem
    )

    @JvmStatic
    val OCCLUDED_SUMMONS_STATUE by register(
        "statue_of_occluded_summons",
        {
            BlockAreaMarker(
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noOcclusion().strength(2.5f, 9999.0f)
                    .sound(SoundType.STONE)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val BROKEN_CURSES_STATUE by register(
        "statue_of_broken_curses",
        {
            BlockAreaMarker(
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noOcclusion().strength(2.5f, 9999.0f)
                    .sound(SoundType.STONE)
            )
        }, ::BlockItem
    )

    @JvmStatic
    val HEART_GLYPH by register(
        "heart_circle_glyph",
        {
            BlockHeartGlyph(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .pushReaction(PushReaction.DESTROY).replaceable()
                    .noCollission()
                    .strength(3f, 1000f)
            )
        },
        ::ItemChalk,
        itemName = "golden_chalk",
    )

    @JvmStatic
    val GLYPH_RITUAL by register(
        "ritual_circle_glyph",
        { BlockCircleGlyph(chalkProperties(MapColor.COLOR_LIGHT_GRAY)) },
        ::ItemChalk,
        itemName = "ritual_chalk",
    )

    @JvmStatic
    val GLYPH_OTHERWHERE by
    register(
        "otherwhere_circle_glyph",
        {
            BlockCircleGlyph(
                ChatFormatting.DARK_PURPLE,
                ParticleTypes.PORTAL,
                chalkProperties(MapColor.COLOR_PURPLE)
            )
        },
        ::ItemChalk,
        itemName = "otherwhere_chalk",
    )

    @JvmStatic
    val GLYPH_INFERNAL by register(
        "infernal_circle_glyph",
        { BlockCircleGlyph(ChatFormatting.DARK_RED, ParticleTypes.FLAME, chalkProperties(MapColor.COLOR_RED)) },
        ::ItemChalk,
        itemName = "infernal_chalk",
    )

    // TODO Maybe make witch's cauldron handle vanilla cauldron interactions
    @JvmStatic
    val fluidCauldron by register(
        "witch_cauldron",
        {
            BlockFluidWitchCauldron(
                BlockBehaviour.Properties.of().strength(2f).sound(SoundType.METAL).mapColor(MapColor.STONE)
            )
        },
        registrar = this,
    )

    @JvmStatic
    fun <T : Block> register(
        name: String,
        blockSupplier: () -> T,
        itemFunction: ((block: Block, Item.Properties) -> BlockItem)? = ::BlockItem,
        registrar: BlockContentRegistrar = this,
        itemRegistrar: ItemContentRegistrar = WitcheryGeneralItems,
        itemName: String = name,
    ): DeferredBlock<T> {
        val registeredBlock = registrar.register(name, blockSupplier)

        if (itemFunction != null) {
            itemRegistrar.registerBlockItem(itemName, registeredBlock::value, itemFunction)
        }

        return registeredBlock
    }

    private fun chalkProperties(color: MapColor) = BlockBehaviour.Properties
        .of()
        .mapColor(color)
        .pushReaction(PushReaction.DESTROY)
        .replaceable()
        .strength(2f, 1000f)
        .noCollission()
}
