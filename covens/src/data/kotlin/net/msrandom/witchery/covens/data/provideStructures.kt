package net.msrandom.witchery.covens.data

import net.msrandom.witchery.covens.WitcheryCovens
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.BiomeTags
import net.minecraft.util.valueproviders.ConstantFloat
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList
import net.msrandom.witchery.init.data.world.FilterEntitiesStructureProcessor
import net.msrandom.witchery.world.gen.structure.StructurePieceOptions
import net.msrandom.witchery.world.gen.structure.WitcheryStructure
import net.neoforged.neoforge.registries.holdersets.AndHolderSet
import net.neoforged.neoforge.registries.holdersets.NotHolderSet
import net.neoforged.neoforge.registries.holdersets.OrHolderSet

@JvmField
internal val WITCH_SHACK_PROCESSOR_LIST: ResourceKey<StructureProcessorList> =
    ResourceKey.create(Registries.PROCESSOR_LIST, WitcheryCovens.identifier(WITCH_SHACK_NAME))

@JvmField
val STANDARD_WITCH_SHACK: ResourceKey<Structure> =
    ResourceKey.create(Registries.STRUCTURE, WitcheryCovens.identifier("${WITCH_SHACK_NAME}_standard"))

@JvmField
val SNOWY_WITCH_SHACK: ResourceKey<Structure> =
    ResourceKey.create(Registries.STRUCTURE, WitcheryCovens.identifier("${WITCH_SHACK_NAME}_snowy"))

@JvmField
val TAIGA_WITCH_SHACK: ResourceKey<Structure> =
    ResourceKey.create(Registries.STRUCTURE, WitcheryCovens.identifier("${WITCH_SHACK_NAME}_taiga"))

@JvmField
val DESERT_WITCH_SHACK: ResourceKey<Structure> =
    ResourceKey.create(Registries.STRUCTURE, WitcheryCovens.identifier("${WITCH_SHACK_NAME}_desert"))

@JvmField
val SAVANNA_WITCH_SHACK: ResourceKey<Structure> =
    ResourceKey.create(Registries.STRUCTURE, WitcheryCovens.identifier("${WITCH_SHACK_NAME}_savanna"))

@JvmField
val COVEN_CIRCLE: ResourceKey<Structure> =
    ResourceKey.create(Registries.STRUCTURE, WitcheryCovens.identifier(COVEN_CIRCLE_NAME))

fun provideStructures(context: BootstrapContext<Structure>) {
    val biomeLookup = context.lookup(Registries.BIOME)

    val covenCircleTemplate = WitcheryCovens.identifier(COVEN_CIRCLE_NAME)

    val witchShackLocation = WitcheryCovens.identifier(WITCH_SHACK_NAME)

    val witchShackProcessors = context.lookup(Registries.PROCESSOR_LIST).getOrThrow(WITCH_SHACK_PROCESSOR_LIST)

    val witchShackOptions = StructurePieceOptions(processors = witchShackProcessors)
    val offsetWitchShackOptions = StructurePieceOptions(groundLevelDelta = 1, processors = witchShackProcessors)

    val covenCircleOptions = StructurePieceOptions(
        groundLevelDelta = 1,
        processors = Holder.direct(StructureProcessorList(listOf(FilterEntitiesStructureProcessor(ConstantFloat.of(0.9f)))))
    )

    val standardWitchShack = WitcheryStructure(
        Structure.StructureSettings.Builder(
            AndHolderSet(
                biomeLookup.getOrThrow(BiomeTags.IS_OVERWORLD),
                OrHolderSet(
                    NotHolderSet(
                        @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS") null,
                        biomeLookup.getOrThrow(DISALLOWS_WITCH_SHACK_STANDARD_TAG),
                    ),
                    biomeLookup.getOrThrow(HAS_WITCH_SHACK_STANDARD_TAG),
                )
            )
        ).terrainAdapation(TerrainAdjustment.BEARD_THIN).build(),
        witchShackLocation.withSuffix("/standard"),
        pieceOptions = witchShackOptions,
    )

    val snowyWitchShack = WitcheryStructure(
        Structure.StructureSettings
            .Builder(biomeLookup.getOrThrow(HAS_WITCH_SHACK_SNOWY_TAG))
            .terrainAdapation(TerrainAdjustment.BEARD_THIN)
            .build(),
        witchShackLocation.withSuffix("/snowy"),
        pieceOptions = witchShackOptions,
    )

    val taigaWitchShack = WitcheryStructure(
        Structure.StructureSettings
            .Builder(AndHolderSet(biomeLookup.getOrThrow(HAS_WITCH_SHACK_TAIGA_TAG)))
            .terrainAdapation(TerrainAdjustment.BEARD_THIN)
            .build(),
        witchShackLocation.withSuffix("/taiga"),
        pieceOptions = offsetWitchShackOptions,
    )

    val desertWitchShack = WitcheryStructure(
        Structure.StructureSettings
            .Builder(biomeLookup.getOrThrow(HAS_WITCH_SHACK_DESERT_TAG))
            .terrainAdapation(TerrainAdjustment.BEARD_THIN)
            .build(),
        witchShackLocation.withSuffix("/desert"),
        pieceOptions = offsetWitchShackOptions,
    )

    val savannaWitchShack = WitcheryStructure(
        Structure.StructureSettings
            .Builder(biomeLookup.getOrThrow(HAS_WITCH_SHACK_SAVANNA_TAG))
            .terrainAdapation(TerrainAdjustment.BEARD_THIN)
            .build(),
        witchShackLocation.withSuffix("/savanna"),
        pieceOptions = witchShackOptions,
    )

    val covenCircle = WitcheryStructure(
        Structure.StructureSettings.Builder(
            AndHolderSet(
                biomeLookup.getOrThrow(BiomeTags.IS_OVERWORLD),
                OrHolderSet(
                    NotHolderSet(
                        @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS") null,
                        biomeLookup.getOrThrow(DISALLOWS_COVEN_CIRCLE_TAG),
                    ),
                    biomeLookup.getOrThrow(HAS_COVEN_CIRCLE_TAG),
                )
            )
        ).terrainAdapation(TerrainAdjustment.BEARD_THIN).build(),
        covenCircleTemplate,
        pieceOptions = covenCircleOptions,
    )

    context.register(STANDARD_WITCH_SHACK, standardWitchShack)
    context.register(SNOWY_WITCH_SHACK, snowyWitchShack)
    context.register(TAIGA_WITCH_SHACK, taigaWitchShack)
    context.register(DESERT_WITCH_SHACK, desertWitchShack)
    context.register(SAVANNA_WITCH_SHACK, savannaWitchShack)
    context.register(COVEN_CIRCLE, covenCircle)
}
