package net.msrandom.witchery.block.wood

import com.google.common.collect.BiMap
import com.google.common.collect.HashBiMap
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.IdMapper
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.BoatItem
import net.minecraft.world.item.HangingSignItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.SignItem
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.grower.TreeGrower
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.WoodType
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import net.minecraft.world.level.material.PushReaction
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import java.util.Optional

class WitcheryWoodType(
    val key: ResourceLocation,
    private val blockRegistrar: BlockContentRegistrar,
    private val itemRegistrar: ItemContentRegistrar,
    private val boatTypeSupplier: () -> Boat.Type,
    val plankFlammability: Int,
    val plankFireSpreadSpeed: Int,
    val blockSetType: BlockSetType,
    leafFactory: (properties: Properties) -> LeavesBlock = ::LeavesBlock,
    randomLeafGetter: (leafBlock: LeavesBlock) -> BlockStateProvider = BlockStateProvider::simple,
    tree: ResourceKey<ConfiguredFeature<*, *>>,
) {
    companion object {
        @JvmField
        internal val ID_MAPPER = IdMapper<WitcheryWoodType>(3)

        @JvmField
        val KEY_MAPPER: BiMap<ResourceLocation, WitcheryWoodType> = HashBiMap.create(3)
    }

    init {
        ID_MAPPER.add(this)
        KEY_MAPPER[key] = this
    }

    val boatType
        get() = boatTypeSupplier()

    val type: WoodType = WoodType.register(WoodType(key.toString(), blockSetType))

    val log by addBlock<Block>("log", {
        WitcheryBlockLog(this, Properties.ofFullCopy(Blocks.OAK_LOG)) // TODO Different Y axis map color
    })

    val strippedLog by addBlock<Block>({ "stripped_${it}_log" }, {
        WitcheryBlockLog(this, Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG))
    })

    private val tagId = ResourceLocation.fromNamespaceAndPath("c", "${key.path}_logs")

    val logsBlockTag: TagKey<Block> = TagKey.create(Registries.BLOCK, tagId)
    val logsItemTag: TagKey<Item> = TagKey.create(Registries.ITEM, tagId)

    val planks by addBlock("planks", {
        object : Block(Properties.ofFullCopy(Blocks.OAK_PLANKS)) {
            override fun getFlammability(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFlammability

            override fun getFireSpreadSpeed(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFireSpreadSpeed
        }
    })

    val wood by addBlock("wood", {
        object : RotatedPillarBlock(Properties.ofFullCopy(Blocks.OAK_WOOD)) {
            override fun getFlammability(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFlammability

            override fun getFireSpreadSpeed(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFlammability
        }
    })

    val strippedWood by addBlock({ "stripped_${it}_wood" }, {
        // TODO Map Color
        object : RotatedPillarBlock(Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)) {
            override fun getFlammability(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFlammability

            override fun getFireSpreadSpeed(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFlammability
        }
    })

    val button by addBlock("button", {
        ButtonBlock(blockSetType, 30, Properties.ofFullCopy(Blocks.OAK_BUTTON))
    })

    val slab by addBlock("slab", {
        object : SlabBlock(Properties.ofFullCopy(Blocks.OAK_SLAB).strength(2.0f, 5.0f)) {
            // Slabs were the only thing in 1.7 that did not follow the "hawthorn burning slower" rule, not sure if it was intentional or not but that is currently being preserved
            override fun getFlammability(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = 5

            override fun getFireSpreadSpeed(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = 20
        }
    })

    val stairs by addBlock<StairBlock>("stairs", {
        object : StairBlock(planks.defaultBlockState(), Properties.ofFullCopy(Blocks.OAK_STAIRS)) {
            override fun getFlammability(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFlammability

            override fun getFireSpreadSpeed(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFireSpreadSpeed
        }
    })

    val pressurePlate by addBlock("pressure_plate", {
        PressurePlateBlock(blockSetType, Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE))
    })

    val trapdoor by addBlock<TrapDoorBlock>("trapdoor", {
        object : TrapDoorBlock(blockSetType, Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)) {}
    })

    // TODO Map colors
    val fence by addBlock("fence", {
        object : FenceBlock(Properties.ofFullCopy(Blocks.OAK_FENCE)) {
            override fun getFlammability(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFlammability

            override fun getFireSpreadSpeed(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFireSpreadSpeed
        }
    })

    val fenceGate by addBlock("fence_gate", {
        object : FenceGateBlock(type, Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)) {
            override fun getFlammability(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFlammability

            override fun getFireSpreadSpeed(
                state: BlockState,
                level: BlockGetter,
                pos: BlockPos,
                direction: Direction
            ) = plankFireSpreadSpeed
        }
    })

    val sapling by addBlock("sapling", {
        WitcheryBlockSapling(
            TreeGrower(
                key.path,
                Optional.empty(),
                Optional.of(tree),
                Optional.empty(),
            ), Properties.ofFullCopy(Blocks.OAK_SAPLING)
        )
    })

    val pottedSapling by addBlock({ "potted_${it}_sapling" }, {
        FlowerPotBlock({ Blocks.FLOWER_POT as FlowerPotBlock },::sapling, Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY))
    }, null)

    val leaves by addBlock("leaves", {
        leafFactory(Properties.ofFullCopy(Blocks.OAK_LEAVES))
    })

    val sign: StandingSignBlock by addBlock("sign", {
        StandingSignBlock(type, Properties.ofFullCopy(Blocks.OAK_SIGN))
    }, { block, properties -> SignItem(properties.stacksTo(16), block, wallSign) })

    val wallSign by addBlock("wall_sign", {
        WallSignBlock(type, Properties.ofFullCopy(Blocks.OAK_WALL_SIGN).lootFrom(::sign))
    }, null)

    val hangingSign: CeilingHangingSignBlock by addBlock("hanging_sign", {
        CeilingHangingSignBlock(type, Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN))
    }, { block, properties -> HangingSignItem(block, wallHangingSign, properties.stacksTo(16)) })

    val wallHangingSign by addBlock("wall_hanging_sign", {
        WallHangingSignBlock(type, Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN).lootFrom(::hangingSign))
    }, null)

    val boat by addItem("boat") { BoatItem(false, boatType, Item.Properties().stacksTo(1)) }
    val chestBoat by addItem("chest_boat") { BoatItem(true, boatType, Item.Properties().stacksTo(1)) }

    val randomLeafGetter: BlockStateProvider by lazy(LazyThreadSafetyMode.NONE) {
        randomLeafGetter(leaves)
    }

    private fun <T : Block> addBlock(
        name: String,
        block: () -> T,
        item: ((Block, Item.Properties) -> BlockItem)? = ::BlockItem
    ) = addBlock({ "${it}_$name" }, block, item)

    private fun <T : Block> addBlock(
        name: (String) -> String,
        block: () -> T,
        item: ((Block, Item.Properties) -> BlockItem)? = ::BlockItem
    ) =
        WitcheryBlocks.register(name(key.path), block, item, blockRegistrar, itemRegistrar)

    private fun addItem(name: String, item: () -> Item) =
        itemRegistrar.register("${key.path}_$name", item)
}
