package net.msrandom.witchery.data.client

import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.blockstates.*
import net.minecraft.data.models.model.ModelLocationUtils
import net.minecraft.data.models.model.ModelTemplates
import net.minecraft.data.models.model.TextureMapping
import net.minecraft.data.models.model.TexturedModel
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.AbstractFurnaceBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.*
import net.msrandom.witchery.data.WitcheryBlockFamilies
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.WitcheryWoodTypes

fun blockId(block: Block) = BuiltInRegistries.BLOCK.getNonDefaultedKey(block)

fun blockModel(id: ResourceLocation): ResourceLocation =
    id.withPrefix("block/")

fun provideBlockModels(generators: BlockModelGenerators) {
    fun rotatedVariants(id: ResourceLocation): List<Variant> {
        val model = blockModel(id)

        return VariantProperties.Rotation.entries.map {
            Variant.variant()
                .with(VariantProperties.MODEL, model)
                .with(VariantProperties.Y_ROT, it)
        }
    }

    fun state(generator: BlockStateGenerator) = generators.blockStateOutput.accept(generator)

    fun simple(block: Block, id: ResourceLocation = blockId(block)) {
        val model = blockModel(id)
        state(MultiVariantGenerator.multiVariant(block, Variant.variant().with(VariantProperties.MODEL, model)))
    }

    fun horizontal(block: Block, id: ResourceLocation = blockId(block)) {
        val model = blockModel(id)

        state(
            MultiVariantGenerator.multiVariant(block, Variant.variant().with(VariantProperties.MODEL, model))
                .with(BlockModelGenerators.createHorizontalFacingDispatch())
        )
    }

    fun glyph(block: Block) {
        var propertyDispatch = PropertyDispatch.property(BlockCircleGlyph.GLYPH)

        for (glyph in BlockCircleGlyph.GLYPH.possibleValues) {
            val variants = rotatedVariants(
                ResourceLocation.fromNamespaceAndPath(
                    WitcheryResurrected.MOD_ID,
                    "glyph/${glyph.serializedName}"
                )
            )

            propertyDispatch = propertyDispatch.select(glyph, variants)
        }

        state(MultiVariantGenerator.multiVariant(block).with(propertyDispatch))
    }

    fun fumeFunnel(block: Block) {
        val id = blockModel(blockId(block))
        var propertyDispatch = PropertyDispatch.properties(
            BlockFumeFunnel.CONNECTIONS,
            HorizontalDirectionalBlock.FACING,
            BlockStateProperties.LIT
        )

        for (possibleState in block.stateDefinition.possibleStates) {
            val connections = possibleState.getValue(BlockFumeFunnel.CONNECTIONS)
            val direction = possibleState.getValue(HorizontalDirectionalBlock.FACING)
            val lit = possibleState.getValue(BlockFumeFunnel.LIT)

            val burningPart = if (lit && connections != BlockFumeFunnel.Connections.TOP) {
                "_burning"
            } else {
                ""
            }

            val connectionsPart =
                if (connections != BlockFumeFunnel.Connections.NONE) {
                    "_${connections.getSerializedName()}"
                } else {
                    ""
                }

            val model = id.withSuffix(burningPart + connectionsPart)
            val rotationIndex = direction.opposite.get2DDataValue()
            val rotation = VariantProperties.Rotation.entries[rotationIndex]
            val variant = Variant.variant().with(VariantProperties.MODEL, model).with(VariantProperties.Y_ROT, rotation)

            propertyDispatch = propertyDispatch.select(connections, direction, lit, variant)
        }

        state(MultiVariantGenerator.multiVariant(block).with(propertyDispatch))
    }

    fun door(block: Block, model: Block) {
        /*        state(
                    block,
                    listOf(DoorBlock.FACING, DoorBlock.HALF, DoorBlock.HINGE, DoorBlock.OPEN),
                    block.stateDefinition.possibleStates.associateWith {
                        listOf(Variant(stateModel(model)))
                    }
                )*/
    }

    fun door(block: Block) = door(block, block)

    /*    fun crop(block: BlockWitchCrop) =
            generators.createCropBlock(
                block,
                block.ageProperty,
                *IntArray(block.ageProperty.possibleValues.size) { it }
            )

        crop(WitcheryBlocks.belladonnaCrop)
        crop(WitcheryBlocks.mandrakeCrop)
        crop(WitcheryBlocks.artichokeCrop)
        crop(WitcheryBlocks.snowbellCrop)*/

    generators.createSimpleFlatItemModel(WitcheryBlocks.belladonnaCrop.asItem())
    generators.createSimpleFlatItemModel(WitcheryBlocks.mandrakeCrop.asItem())
    generators.createSimpleFlatItemModel(WitcheryBlocks.artichokeCrop.asItem())
    generators.createSimpleFlatItemModel(WitcheryBlocks.snowbellCrop.asItem())

    for (item in WitcheryEntities.spawnEggRegistrar.entries) {
        generators.delegateItemModel(item, ModelLocationUtils.decorateItemModelLocation("template_spawn_egg"))
    }

    simple(WitcheryBlocks.WILD_BRAMBLE)
    simple(WitcheryBlocks.ENDER_BRAMBLE)
    simple(WitcheryBlocks.VOID_BRAMBLE)
    generators.skipAutoItemBlock(WitcheryBlocks.ENDER_BRAMBLE)
    generators.skipAutoItemBlock(WitcheryBlocks.WILD_BRAMBLE)
    generators.skipAutoItemBlock(WitcheryBlocks.VOID_BRAMBLE)
    simple(WitcheryBlocks.GLINT_WEED)
    generators.skipAutoItemBlock(WitcheryBlocks.GLINT_WEED)
    state(
        MultiVariantGenerator.multiVariant(
            WitcheryBlocks.LEAPING_LILY,
            *rotatedVariants(blockId(Blocks.LILY_PAD)).toTypedArray()
        )
    )
    generators.skipAutoItemBlock(WitcheryBlocks.LEAPING_LILY)
    simple(WitcheryBlocks.EMBER_MOSS)
    generators.skipAutoItemBlock(WitcheryBlocks.EMBER_MOSS)
    simple(WitcheryBlocks.DEMON_HEART)
    generators.skipAutoItemBlock(WitcheryBlocks.DEMON_HEART)
    simple(WitcheryBlocks.WALL_DEMON_HEART, blockId(WitcheryBlocks.DEMON_HEART))
    door(WitcheryBlocks.ROWAN_DOOR)
    door(WitcheryBlocks.ALDER_DOOR)
    door(WitcheryBlocks.DISGUISED_ALDER_DOOR, WitcheryBlocks.ALDER_DOOR)
    door(WitcheryBlocks.hawthornDoor)
    simple(WitcheryBlocks.CHALICE)
    simple(WitcheryBlocks.FULL_CHALICE)

    fun axisCandelabra(block: Block) {
        val model = blockModel(blockId(block))

        state(
            MultiVariantGenerator
                .multiVariant(block)
                .with(
                    PropertyDispatch
                        .property(AxisBlockCandelabra.AXIS)
                        .select(
                            Direction.Axis.X,
                            Variant.variant()
                                .with(VariantProperties.MODEL, model)
                                .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90),
                        )
                        .select(
                            Direction.Axis.Z,
                            Variant.variant()
                                .with(VariantProperties.MODEL, model),
                        )
                )
        )
    }

    axisCandelabra(WitcheryBlocks.CANDELABRA_3)
    simple(WitcheryBlocks.CANDELABRA_5)
    axisCandelabra(WitcheryBlocks.CANDELABRA_7)
    simple(WitcheryBlocks.CANDELABRA_9)

    simple(WitcheryBlocks.PLACED_ITEM)
    generators.createAxisAlignedPillarBlock(WitcheryBlocks.WICKER_BUNDLE, TexturedModel.COLUMN)
    generators.createAxisAlignedPillarBlock(WitcheryBlocks.BLOODIED_WICKER_BUNDLE, TexturedModel.COLUMN)
    simple(WitcheryBlocks.STATUE_GODDESS, blockId(Blocks.STONE))
    generators.skipAutoItemBlock(WitcheryBlocks.STATUE_GODDESS)

    for (family in arrayOf(WitcheryBlockFamilies.ROWAN, WitcheryBlockFamilies.ALDER, WitcheryBlockFamilies.HAWTHORN)) {
        generators.family(family.baseBlock).generateFor(family)
    }

    for (woodType in arrayOf(WitcheryWoodTypes.ROWAN, WitcheryWoodTypes.ALDER, WitcheryWoodTypes.HAWTHORN)) {
        generators
            .woodProvider(woodType.log)
            .logWithHorizontal(woodType.log)
            .wood(woodType.wood)

        generators
            .woodProvider(woodType.strippedLog)
            .logWithHorizontal(woodType.strippedLog)
            .wood(woodType.strippedWood)

        generators.createPlant(woodType.sapling, woodType.pottedSapling, BlockModelGenerators.TintState.NOT_TINTED)

        generators.createHangingSign(woodType.strippedLog, woodType.hangingSign, woodType.wallHangingSign)
    }

    run {
        val berryLeavesId = WitcheryResurrected.identifier("rowan_berry_leaves")
        val leavesModel = TexturedModel.LEAVES.create(WitcheryWoodTypes.ROWAN.leaves, generators.modelOutput)

        val berryLeavesModel = ModelTemplates.LEAVES.create(
            blockModel(berryLeavesId),
            TextureMapping.cube(berryLeavesId.withPrefix("block/")),
            generators.modelOutput,
        )

        state(
            MultiVariantGenerator.multiVariant(WitcheryWoodTypes.ROWAN.leaves)
                .with(
                    PropertyDispatch
                        .property(BlockRowanLeaves.HAS_BERRIES)
                        .select(false, Variant.variant().with(VariantProperties.MODEL, leavesModel))
                        .select(true, Variant.variant().with(VariantProperties.MODEL, berryLeavesModel))
                )
        )
    }

    generators.createTrivialBlock(WitcheryWoodTypes.ALDER.leaves, TexturedModel.LEAVES)
    generators.createTrivialBlock(WitcheryWoodTypes.HAWTHORN.leaves, TexturedModel.LEAVES)

    run {
        val bottomLeft = ModelTemplates.DOOR_BOTTOM_LEFT.getDefaultModelLocation(WitcheryBlocks.ALDER_DOOR)
        val bottomLeftOpen = ModelTemplates.DOOR_BOTTOM_LEFT_OPEN.getDefaultModelLocation(WitcheryBlocks.ALDER_DOOR)
        val bottomRight = ModelTemplates.DOOR_BOTTOM_RIGHT.getDefaultModelLocation(WitcheryBlocks.ALDER_DOOR)
        val bottomRightOpen = ModelTemplates.DOOR_BOTTOM_RIGHT_OPEN.getDefaultModelLocation(WitcheryBlocks.ALDER_DOOR)
        val topLeft = ModelTemplates.DOOR_TOP_LEFT.getDefaultModelLocation(WitcheryBlocks.ALDER_DOOR)
        val topLeftOpen = ModelTemplates.DOOR_TOP_LEFT_OPEN.getDefaultModelLocation(WitcheryBlocks.ALDER_DOOR)
        val right = ModelTemplates.DOOR_TOP_RIGHT.getDefaultModelLocation(WitcheryBlocks.ALDER_DOOR)
        val topRightOpen = ModelTemplates.DOOR_TOP_RIGHT_OPEN.getDefaultModelLocation(WitcheryBlocks.ALDER_DOOR)

        generators.blockStateOutput.accept(
            BlockModelGenerators.createDoor(
                WitcheryBlocks.DISGUISED_ALDER_DOOR,
                bottomLeft,
                bottomLeftOpen,
                bottomRight,
                bottomRightOpen,
                topLeft,
                topLeftOpen,
                right,
                topRightOpen,
            )
        );
    }

    generators.createMultiface(WitcheryBlocks.SPANISH_MOSS)

    val kettleId = blockId(WitcheryBlocks.KETTLE)

    val kettleModel = blockModel(kettleId)
    val hangingKettle = blockModel(kettleId.withPrefix("hanging_"))

    state(
        MultiVariantGenerator.multiVariant(WitcheryBlocks.KETTLE)
            .with(
                PropertyDispatch
                    .property(BlockKettle.PLACEMENT)
                    .select(
                        BlockKettle.Placement.X_AXIS,
                        Variant.variant()
                            .with(VariantProperties.MODEL, kettleModel)
                            .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90),
                    )
                    .select(
                        BlockKettle.Placement.Z_AXIS,
                        Variant.variant()
                            .with(VariantProperties.MODEL, kettleModel)
                    )
                    .select(
                        BlockKettle.Placement.HANGING,
                        Variant.variant()
                            .with(VariantProperties.MODEL, hangingKettle)
                    )
            )
    )

    val altarModel = blockModel(blockId(WitcheryBlocks.ALTAR))

    run {
        var propertyDispatch = PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_AXIS, BlockAltar.PART)

        for (state in WitcheryBlocks.ALTAR.stateDefinition.possibleStates) {
            val axis = state.getValue(BlockAltar.AXIS)
            val part = state.getValue(BlockAltar.PART)

            var backCorner = false
            var frontCorner = false
            var backCenter = false
            var frontCenter = false

            when (part) {
                BlockAltar.Part.BACK_LEFT, BlockAltar.Part.FRONT_RIGHT -> backCorner = true
                BlockAltar.Part.BACK_RIGHT, BlockAltar.Part.FRONT_LEFT -> frontCorner = true
                BlockAltar.Part.BACK_MIDDLE -> backCenter = true
                BlockAltar.Part.FRONT_MIDDLE -> frontCenter = true
                else -> {}
            }

            var rotation = VariantProperties.Rotation.R0
            if (part == BlockAltar.Part.BACK_RIGHT || part == BlockAltar.Part.FRONT_RIGHT) {
                rotation = VariantProperties.Rotation.R180
            }

            if (axis == Direction.Axis.X) {
                rotation = if (rotation == VariantProperties.Rotation.R180) {
                    VariantProperties.Rotation.R270
                } else {
                    VariantProperties.Rotation.R90
                }
            }

            val newModel = when {
                backCorner -> ResourceLocation.fromNamespaceAndPath(altarModel.namespace, altarModel.path + "_back_corner")
                frontCorner -> ResourceLocation.fromNamespaceAndPath(altarModel.namespace, altarModel.path + "_front_corner")
                backCenter -> ResourceLocation.fromNamespaceAndPath(altarModel.namespace, altarModel.path + "_back_center")
                frontCenter -> ResourceLocation.fromNamespaceAndPath(altarModel.namespace, altarModel.path + "_front_center")
                else -> altarModel
            }

            propertyDispatch = propertyDispatch.select(
                axis,
                part,
                Variant.variant().with(VariantProperties.MODEL, newModel).with(VariantProperties.Y_ROT, rotation)
            )
        }

        state(MultiVariantGenerator.multiVariant(WitcheryBlocks.ALTAR).with(propertyDispatch))
    }

    generators.skipAutoItemBlock(WitcheryBlocks.creativeAltar)

    state(
        MultiVariantGenerator.multiVariant(
            WitcheryBlocks.creativeAltar,
            Variant.variant().with(VariantProperties.MODEL, altarModel),
        ),
    )

    simple(WitcheryBlocks.POPPET_SHELF)

    run {
        val model = blockModel(blockId(WitcheryBlocks.WITCHES_OVEN))

        val unlitVariant = Variant.variant().with(VariantProperties.MODEL, model)
        val litVariant = Variant.variant().with(VariantProperties.MODEL, model.withSuffix("_burning"))

        state(
            MultiVariantGenerator
                .multiVariant(WitcheryBlocks.WITCHES_OVEN)
                .with(PropertyDispatch.property(AbstractFurnaceBlock.LIT).select(false, unlitVariant).select(true, litVariant))
                .with(BlockModelGenerators.createHorizontalFacingDispatch())
        )
    }

    fumeFunnel(WitcheryBlocks.FUME_FUNNEL)
    fumeFunnel(WitcheryBlocks.FILTERED_FUME_FUNNEL)
    horizontal(WitcheryBlocks.DISTILLERY)
    simple(WitcheryBlocks.OCCLUDED_SUMMONS_STATUE, blockId(Blocks.STONE))
    simple(WitcheryBlocks.BROKEN_CURSES_STATUE, blockId(Blocks.STONE))
    generators.skipAutoItemBlock(WitcheryBlocks.BROKEN_CURSES_STATUE)
    generators.skipAutoItemBlock(WitcheryBlocks.OCCLUDED_SUMMONS_STATUE)

    state(
        MultiVariantGenerator.multiVariant(
            WitcheryBlocks.HEART_GLYPH,
            *rotatedVariants(
                ResourceLocation.fromNamespaceAndPath(
                    WitcheryResurrected.MOD_ID,
                    "glyph/heart"
                )
            ).toTypedArray()
        )
    )

    glyph(WitcheryBlocks.GLYPH_RITUAL)
    glyph(WitcheryBlocks.GLYPH_OTHERWHERE)
    glyph(WitcheryBlocks.GLYPH_INFERNAL)

    generators.createSimpleFlatItemModel(WitcheryBlocks.HEART_GLYPH.asItem())
    generators.createSimpleFlatItemModel(WitcheryBlocks.GLYPH_RITUAL.asItem())
    generators.createSimpleFlatItemModel(WitcheryBlocks.GLYPH_OTHERWHERE.asItem())
    generators.createSimpleFlatItemModel(WitcheryBlocks.GLYPH_INFERNAL.asItem())
}
