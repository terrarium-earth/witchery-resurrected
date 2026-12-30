package net.msrandom.witchery.dreams.block

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemNameBlockItem
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.witchery.block.BlockWitchCrop
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.mutations.block.BlockWormwoodCrop
import net.msrandom.witchery.util.getValue

object DreamBlocks : BlockContentRegistrar(WitcheryDreams.MOD_ID) {
    private val dreamWeaverProperties = BlockBehaviour.Properties.of()
        .mapColor(MapColor.PLANT)
        .pushReaction(PushReaction.DESTROY)
        .replaceable()
        .strength(1f)
        .sound(SoundType.WOOD)
        .noCollission()

    @JvmStatic
    val wormwoodCrop by WitcheryBlocks.register("wormwood", {
        BlockWormwoodCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT))
    }, ::ItemNameBlockItem, this, DreamItems, itemName = "wormwood_seeds")

    @JvmStatic
    val minedrakeCrop by WitcheryBlocks.register("minedrake", {
        BlockWitchCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT), false)
    }, ::ItemNameBlockItem, this, DreamItems, itemName = "minedrake_bulb")

    @JvmStatic
    val spiritPortal by create(
        "spirit_portal",
        { BlockSpiritPortal(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_PORTAL)) },
        item = null,
    )

    @JvmStatic
    val wispyCotton by create(
        "wispy_cotton",
        {
            WispyCottonBlock(
                BlockBehaviour.Properties
                    .of()
                    .strength(0f)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noCollission()
                    .pushReaction(PushReaction.DESTROY)
            )
        },
    )

    @JvmStatic
    val fleetFootDreamWeaver by create(
        "dream_weaver_of_fleet_foot",
        {
            BlockDreamWeaver(dreamWeaverProperties, MobEffects.DAMAGE_BOOST, MobEffects.MOVEMENT_SLOWDOWN, 7200, null)
        },
        { BlockItem(it, Item.Properties().rarity(Rarity.UNCOMMON)) },
    )

    @JvmStatic
    val ironArmDreamWeaver by create(
        "dream_weaver_of_iron_arm",
        {
            BlockDreamWeaver(dreamWeaverProperties, MobEffects.DIG_SPEED, MobEffects.DIG_SLOWDOWN, 7200, null)
        },
        { BlockItem(it, Item.Properties().rarity(Rarity.UNCOMMON)) },
    )

    @JvmStatic
    val fastingDreamWeaver by create(
        "dream_weaver_of_fasting",
        {
            BlockDreamWeaver(
                dreamWeaverProperties,
                MobEffects.SATURATION,
                MobEffects.HUNGER,
                4800,
                BlockDreamWeaver.Modifier.LONGER_DREAMS,
            )
        },
        { BlockItem(it, Item.Properties().rarity(Rarity.UNCOMMON)) },
    )

    @JvmStatic
    val nightmaresDreamWeaver by create(
        "dream_weaver_of_nightmares",
        {
            BlockDreamWeaver(
                dreamWeaverProperties,
                MobEffects.WEAKNESS,
                MobEffects.BLINDNESS,
                1200,
                BlockDreamWeaver.Modifier.CAUSES_NIGHTMARES,
            )
        },
        { BlockItem(it, Item.Properties().rarity(Rarity.UNCOMMON)) },
    )

    @JvmStatic
    val intensityDreamWeaver by create(
        "dream_weaver_of_intensity",
        {
            BlockDreamWeaver(
                dreamWeaverProperties,
                MobEffects.NIGHT_VISION,
                MobEffects.BLINDNESS,
                300,
                BlockDreamWeaver.Modifier.ENHANCED_DREAMS,
            )
        },
        { BlockItem(it, Item.Properties().rarity(Rarity.UNCOMMON)) },
    )

    @JvmStatic
    val spinningWheel by create(
        "spinning_wheel",
        {
            BlockSpinningWheel(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(3.5f)
                    .sound(SoundType.WOOD)
                    .noCollission()
                    .pushReaction(PushReaction.IGNORE)
            )
        })

    @JvmStatic
    val flowingSpirit by create(
        "flowing_spirit",
        {
            BlockFlowingSpirit(
                BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.DIAMOND),
                MobEffectInstance(MobEffects.REGENERATION, 100, 1),
                MobEffectInstance(MobEffects.WEAKNESS, 300, 1)
            )
        },
        null
    )

    @JvmStatic
    val hollowTears by create(
        "hollow_tears",
        {
            BlockHollowTears(
                BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.COLOR_BLUE),
                MobEffectInstance(MobEffects.WEAKNESS, 100, 1),
                MobEffectInstance(MobEffects.REGENERATION, 100, 1)
            )
        },
        null
    )

    private fun <T : Block> create(
        name: String,
        block: () -> T,
        item: ((Block) -> BlockItem)? = { BlockItem(it, Item.Properties()) }
    ) =
        WitcheryBlocks.register(name, block, item?.let { { block, _ -> it(block) } }, this, DreamItems)
}
