package net.msrandom.witchery.data

import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.BiomeTags
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.data.tags.*
import net.msrandom.witchery.init.data.world.WitcheryStructures
import net.msrandom.witchery.world.gen.structure.StructurePieceOptions
import net.msrandom.witchery.world.gen.structure.WitcheryStructure
import net.neoforged.neoforge.registries.holdersets.AndHolderSet
import net.neoforged.neoforge.registries.holdersets.NotHolderSet
import net.neoforged.neoforge.registries.holdersets.OrHolderSet

@JvmField
val STRAW_MAN_STANDARD: ResourceKey<Structure> = ResourceKey.create(Registries.STRUCTURE, WitcheryResurrected.identifier(STRAW_MAN_STANDARD_NAME))

@JvmField
val STRAW_MAN_HOT: ResourceKey<Structure> = ResourceKey.create(Registries.STRUCTURE, WitcheryResurrected.identifier(STRAW_MAN_HOT_NAME))

@JvmField
val STRAW_MAN_COLD: ResourceKey<Structure> = ResourceKey.create(Registries.STRUCTURE, WitcheryResurrected.identifier(STRAW_MAN_COLD_NAME))

fun provideStructures(context: BootstrapContext<Structure>) {
    val biomeLookup = context.lookup(Registries.BIOME)

    val strawManOptions = StructurePieceOptions(groundLevelDelta = 1)

    val standardStrawMan = WitcheryStructure(
        Structure.StructureSettings.Builder(
            AndHolderSet(
                biomeLookup.getOrThrow(BiomeTags.IS_OVERWORLD),
                OrHolderSet(
                    NotHolderSet(
                        @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS") null,
                        biomeLookup.getOrThrow(DISALLOWS_STRAW_MAN_STANDARD),
                    ),
                    biomeLookup.getOrThrow(HAS_STRAW_MAN_STANDARD),
                )
            )
        ).terrainAdapation(TerrainAdjustment.BEARD_THIN).build(),
        WitcheryStructures.STANDARD_STRAW_MAN_STRUCTURE_NBT,
        strawManOptions,
    )

    val hotStrawMan = WitcheryStructure(
        Structure.StructureSettings
            .Builder(biomeLookup.getOrThrow(HAS_STRAW_MAN_HOT))
            .terrainAdapation(TerrainAdjustment.BEARD_THIN)
            .build(),
        WitcheryStructures.BASE_STRAW_MAN_STRUCTURE_NBT.withSuffix("/hot"),
        strawManOptions,
    )

    val coldStrawMan = WitcheryStructure(
        Structure.StructureSettings
            .Builder(biomeLookup.getOrThrow(HAS_STRAW_MAN_COLD))
            .terrainAdapation(TerrainAdjustment.BEARD_THIN)
            .build(),
        WitcheryStructures.BASE_STRAW_MAN_STRUCTURE_NBT.withSuffix("/cold"),
        strawManOptions,
    )

    context.register(STRAW_MAN_STANDARD, standardStrawMan)
    context.register(STRAW_MAN_COLD, coldStrawMan)
    context.register(STRAW_MAN_HOT, hotStrawMan)
}
