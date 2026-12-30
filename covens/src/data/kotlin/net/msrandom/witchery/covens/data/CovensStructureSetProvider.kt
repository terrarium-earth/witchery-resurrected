package net.msrandom.witchery.covens.data

import net.minecraft.core.Vec3i
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.world.level.levelgen.structure.StructureSet
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement
import net.msrandom.witchery.data.*
import java.util.*

fun overrideBaseStructures(context: BootstrapContext<StructureSet>) {
    val structures = context.lookup(Registries.STRUCTURE)

    context.register(
        LEGACY_STRUCTURE_SET_KEY,
        StructureSet(
            listOf(
                StructureSet.entry(structures.getOrThrow(STRAW_MAN_STANDARD)),
                StructureSet.entry(structures.getOrThrow(STRAW_MAN_COLD)),
                StructureSet.entry(structures.getOrThrow(STRAW_MAN_HOT)),

                StructureSet.entry(structures.getOrThrow(STANDARD_WITCH_SHACK)),
                StructureSet.entry(structures.getOrThrow(SNOWY_WITCH_SHACK)),
                StructureSet.entry(structures.getOrThrow(TAIGA_WITCH_SHACK)),
                StructureSet.entry(structures.getOrThrow(DESERT_WITCH_SHACK)),
                StructureSet.entry(structures.getOrThrow(SAVANNA_WITCH_SHACK)),
                StructureSet.entry(structures.getOrThrow(COVEN_CIRCLE)),
            ),
            RandomSpreadStructurePlacement(
                Vec3i.ZERO,
                StructurePlacement.FrequencyReductionMethod.LEGACY_TYPE_3,
                0.75f,
                DEFAULT_LEGACY_STRUCTURE_SALT,
                Optional.empty(),
                DEFAULT_LEGACY_STRUCTURE_SPACING,
                DEFAULT_LEGACY_STRUCTURE_SEPARATION,
                RandomSpreadType.LINEAR,
            ),
        )
    )
}
