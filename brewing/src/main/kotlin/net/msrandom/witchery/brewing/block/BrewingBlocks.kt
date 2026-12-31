package net.msrandom.witchery.brewing.block

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.item.BlockItem
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.init.WitcheryBlocks
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.DoubleHighBlockItem
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.FenceBlock
import net.minecraft.world.level.block.FenceGateBlock
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.StairBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.PushReaction
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.witchery.init.PERPETUAL_ICE_SET
import net.msrandom.witchery.util.getValue

object BrewingBlocks : BlockContentRegistrar(WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val gasBrew by create(
        "gas_brew",
        { GasBrewBlock(BlockBehaviour.Properties.of()
            .randomTicks()
            .noCollission()
            .strength(-1.0F, 3600000.0F)
            .noLootTable()
        ) },
        null
    )

    @JvmStatic
    val liquidBrew by create(
        "liquid_brew",
        { BlockLiquidBrew(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)) },
        null
    )

    @JvmStatic
    val heldWater by create(
        "held_water",
        {
            TemporaryHoldBlock(
                Blocks.WATER.defaultBlockState(),
                BlockBehaviour.Properties.of()
                    .noCollission()
                    .mapColor(MapColor.NONE)
                    .noLootTable()
            )
        },
        null,
    )

    @JvmStatic
    val heldLava by create(
        "held_lava",
        {
            TemporaryHoldBlock(
                Blocks.LAVA.defaultBlockState(),
                BlockBehaviour.Properties.of()
                    .noCollission()
                    .mapColor(MapColor.NONE)
                    .noLootTable()
            )
        },
        null,
    )

    @JvmStatic
    val spreadingLily by create("spreading_lily_pad", {
        BlockWitchLilyPad(BlockBehaviour.Properties.ofFullCopy(Blocks.LILY_PAD))
    }, null)

    @JvmStatic
    val perpetualIceDoor by create("ice_door", {
        DoorBlock(
            PERPETUAL_ICE_SET,
            BlockBehaviour.Properties
                .of()
                .mapColor(MapColor.ICE)
                .sound(SoundType.GLASS)
                .strength(2f, 5f)
                .noOcclusion()
        )
    }, ::DoubleHighBlockItem)

    @JvmStatic
    val perpetualIceStairs by create(
        "ice_stairs",
        {
            StairBlock(
                Blocks.ICE.defaultBlockState(),
                BlockBehaviour.Properties
                    .of()
                    .strength(2f, 5f)
                    .mapColor(MapColor.ICE)
                    .sound(SoundType.GLASS)
                    .friction(0.98f)
                    .noOcclusion()
            )
        })

    @JvmStatic
    val perpetualIceSlab: SlabBlock by create("ice_slab", {
        SlabBlock(
            BlockBehaviour.Properties
                .of()
                .strength(2f, 5f)
                .mapColor(MapColor.ICE)
                .sound(SoundType.GLASS)
                .noOcclusion()
                .friction(0.98f)
        )
    })

    @JvmStatic
    val perpetualIceFence by create("ice_fence", {
        FenceBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.ICE)
                .strength(2.0f, 5.0f)
                .sound(SoundType.GLASS)
                .noOcclusion()
        )
    })

    @JvmStatic
    val perpetualIceFenceGate by create("ice_fence_gate", {
        FenceGateBlock(
            BlockBehaviour.Properties.of()
                .strength(2f, 5f)
                .mapColor(MapColor.ICE)
                .sound(SoundType.GLASS)
                .noOcclusion(),
            SoundEvents.FENCE_GATE_OPEN, // TODO Dedicated sounds
            SoundEvents.FENCE_GATE_CLOSE,
        )
    })

    @JvmStatic
    val perpetualIcePressurePlate by create("ice_pressure_plate", {
        BlockPerpetualIcePressurePlate(
            PERPETUAL_ICE_SET,
            BlockBehaviour.Properties
                .of()
                .strength(2f, 5f)
                .mapColor(MapColor.ICE)
                .sound(SoundType.GLASS)
                .noOcclusion(),
        )
    })

    @JvmStatic
    val disease by WitcheryBlocks.register("disease", {
        BlockDisease(
            BlockBehaviour.Properties.of()
                .mapColor(DyeColor.RED)
                .replaceable()
                .noCollission()
                .strength(100.0F)
                .pushReaction(PushReaction.DESTROY)
                .noLootTable()
                .liquid()
                .sound(SoundType.EMPTY)
        )
    }, null)

    private fun <T : Block> create(
        name: String,
        block: () -> T,
        item: ((Block, Item.Properties) -> BlockItem)? = ::BlockItem
    ) =
        WitcheryBlocks.register(name, block, item, this, BrewingItems)
}
