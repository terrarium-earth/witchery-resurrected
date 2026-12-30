package net.msrandom.witchery.data

import net.minecraft.core.Vec3i
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.levelgen.structure.StructureSet
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement
import net.msrandom.witchery.WitcheryResurrected
import java.util.Optional

const val DEFAULT_LEGACY_STRUCTURE_SALT = 10387312

// TODO Figure out good value for this. 1.7's was 20, vanilla villages were 32 and now are 34, so current value is 20 + (34 - 32)
//  Most likely keep as is since it has a nice side-effect of making structures more likely to be close to villages, which can have really nice effects for things like witch shacks
const val DEFAULT_LEGACY_STRUCTURE_SPACING = 22

const val DEFAULT_LEGACY_STRUCTURE_SEPARATION = 8

@JvmField
val LEGACY_STRUCTURE_SET_KEY: ResourceKey<StructureSet> = ResourceKey.create(Registries.STRUCTURE_SET, WitcheryResurrected.identifier("legacy"))

fun provideStructureSets(context: BootstrapContext<StructureSet>) {
    val structures = context.lookup(Registries.STRUCTURE)

    context.register(
        LEGACY_STRUCTURE_SET_KEY,
        StructureSet(
            listOf(
                StructureSet.entry(structures.getOrThrow(STRAW_MAN_STANDARD)),
                StructureSet.entry(structures.getOrThrow(STRAW_MAN_COLD)),
                StructureSet.entry(structures.getOrThrow(STRAW_MAN_HOT)),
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
