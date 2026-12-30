package net.msrandom.witchery.world.gen.structure

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.mojang.serialization.RecordBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.level.levelgen.VerticalAnchor
import net.minecraft.world.level.levelgen.WorldGenerationContext
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider
import net.minecraft.world.level.levelgen.structure.*
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager
import net.msrandom.witchery.init.data.world.WitcheryStructures
import net.neoforged.neoforge.common.world.PieceBeardifierModifier
import java.util.*

typealias PieceFactory = (context: GenerationContext, position: BlockPos, rotation: Rotation) -> WitcheryStructure.Piece

data class StructurePieceOptions(
    val groundLevelDelta: Int = 0,
    val processors: Holder<StructureProcessorList> = EMPTY_PROCESSOR_LIST,
) {
    companion object {
        private val EMPTY_PROCESSOR_LIST = Holder.direct(StructureProcessorList(emptyList()))

        @JvmField
        val CODEC: MapCodec<StructurePieceOptions> = RecordCodecBuilder.mapCodec {
            it.group(
                Codec.INT.optionalFieldOf("ground_level_delta", 0).forGetter(StructurePieceOptions::groundLevelDelta),
                StructureProcessorType.LIST_CODEC
                    .optionalFieldOf("processors", EMPTY_PROCESSOR_LIST)
                    .forGetter(StructurePieceOptions::processors),
            ).apply(it, ::StructurePieceOptions)
        }
    }
}

open class WitcheryStructure(
    settings: StructureSettings,
    private val type: StructureType<out WitcheryStructure>,
    private val templateLocation: ResourceLocation,
    private val pieceOptions: StructurePieceOptions,
    private val pieceFactory: PieceFactory,
    private val startHeight: HeightProvider,
    private val inOcean: Boolean,
) : Structure(settings) {
    constructor(
        settings: StructureSettings,
        templateLocation: ResourceLocation,
        pieceOptions: StructurePieceOptions,
        startHeight: HeightProvider = DEFAULT_HEIGHT,
        inOcean: Boolean = false,
    ) : this(
        settings,
        WitcheryStructures.simpleStructure,
        templateLocation,
        pieceOptions,
        { context, position, rotation ->
            Piece(
                WitcheryStructures.simpleStructurePieceType,
                context.structureTemplateManager(),
                templateLocation,
                position,
                rotation,
                settings.terrainAdaptation(),
                pieceOptions,
            )
        },
        startHeight,
        inOcean,
    )

    override fun findGenerationPoint(context: GenerationContext): Optional<GenerationStub> {
        val chunkPos = context.chunkPos()
        val chunkGenerator = context.chunkGenerator()
        val heightAccessor = context.heightAccessor()
        val random = context.random()

        val startHeight = startHeight.sample(
            random,
            WorldGenerationContext(chunkGenerator, heightAccessor),
        )

        val pos = BlockPos(chunkPos.minBlockX, startHeight, chunkPos.minBlockZ)
        val rotation = Rotation.getRandom(random)

        val piece = pieceFactory(
            context,
            pos,
            rotation,
        )

        val boundingBox = piece.boundingBox

        val x = (boundingBox.maxX() + boundingBox.minX()) / 2
        val z = (boundingBox.maxZ() + boundingBox.minZ()) / 2

        val y = pos.y + chunkGenerator.getFirstFreeHeight(
            x,
            z,
            if (inOcean) {
                Heightmap.Types.OCEAN_FLOOR_WG
            } else {
                Heightmap.Types.WORLD_SURFACE_WG
            },
            heightAccessor,
            context.randomState(),
        )

        val yOffset = boundingBox.minY() + pieceOptions.groundLevelDelta

        piece.move(0, y - yOffset, 0)

        return Optional.of(GenerationStub(BlockPos(x, y, z)) {
            it.addPiece(piece)
        })
    }

    override fun type() = type

    companion object {
        private val DEFAULT_HEIGHT = ConstantHeight.of(VerticalAnchor.absolute(0))

        @JvmField
        val SIMPLE_CODEC = codec(::WitcheryStructure)

        fun <T : WitcheryStructure> codecElements(instance: RecordCodecBuilder.Instance<T>) = instance.group(
            settingsCodec(instance),
            ResourceLocation.CODEC.fieldOf("template").forGetter(WitcheryStructure::templateLocation),
            StructurePieceOptions.CODEC.forGetter(WitcheryStructure::pieceOptions),
            HeightProvider.CODEC.optionalFieldOf("start_height", DEFAULT_HEIGHT).forGetter(WitcheryStructure::startHeight),
            Codec.BOOL.optionalFieldOf("in_ocean", false).forGetter(WitcheryStructure::inOcean),
        )!!

        fun codec(factory: (
            settings: StructureSettings,
            templateLocation: ResourceLocation,
            pieceOptions: StructurePieceOptions,
            startHeight: HeightProvider,
            inOcean: Boolean,
        ) -> WitcheryStructure): MapCodec<WitcheryStructure> =
            RecordCodecBuilder.mapCodec {
                codecElements(it).apply(it, factory)
            }
    }

    open class Piece : TemplateStructurePiece, PieceBeardifierModifier {
        private val terrainAdjustment: TerrainAdjustment
        private val options: StructurePieceOptions

        constructor(
            type: StructurePieceType,
            templateManager: StructureTemplateManager,
            templateLocation: ResourceLocation,
            position: BlockPos,
            rotation: Rotation,
            terrainAdjustment: TerrainAdjustment,
            options: StructurePieceOptions,
        ) : super(
            type,
            0,
            templateManager,
            templateLocation,
            templateLocation.toString(),
            StructurePlaceSettings().setRotation(rotation).setFinalizeEntities(true),
            position,
        ) {
            this.terrainAdjustment = terrainAdjustment
            this.options = options
        }

        constructor(type: StructurePieceType, context: StructurePieceSerializationContext, tag: CompoundTag) : super(
            type,
            tag,
            context.structureTemplateManager(),
            {
                StructurePlaceSettings()
                    .setRotation(Rotation.valueOf(tag.getString("rotation")))
                    .setFinalizeEntities(true)
            },
        ) {
            this.terrainAdjustment =
                TerrainAdjustment.CODEC.parse(NbtOps.INSTANCE, tag.get("terrain_adjustment")).orThrow

            this.options = NbtOps.INSTANCE.getMap(tag).flatMap {
                StructurePieceOptions.CODEC.decode(NbtOps.INSTANCE, it)
            }.orThrow
        }

        constructor(context: StructurePieceSerializationContext, tag: CompoundTag) : this(
            WitcheryStructures.simpleStructurePieceType,
            context,
            tag,
        )

        override fun addAdditionalSaveData(context: StructurePieceSerializationContext, tag: CompoundTag) {
            super.addAdditionalSaveData(context, tag)

            tag.putString("rotation", rotation.name)

            tag.put(
                "terrain_adjustment",
                TerrainAdjustment.CODEC.encodeStart(NbtOps.INSTANCE, terrainAdjustment).orThrow,
            )

            val prefix = NbtOps.INSTANCE.mapBuilder()
            StructurePieceOptions.CODEC.encode(options, NbtOps.INSTANCE, prefix)

            prefix.build(tag)
        }

        override fun handleDataMarker(
            name: String,
            pos: BlockPos,
            level: ServerLevelAccessor,
            random: RandomSource,
            box: BoundingBox
        ) {
        }

        override fun getBeardifierBox(): BoundingBox = getBoundingBox()
        override fun getTerrainAdjustment() = terrainAdjustment
        override fun getGroundLevelDelta() = options.groundLevelDelta
    }
}
