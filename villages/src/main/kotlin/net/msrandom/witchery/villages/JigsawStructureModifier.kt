package net.msrandom.witchery.villages

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure
import net.msrandom.witchery.util.globalServer
import net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType
import net.neoforged.neoforge.registries.datamaps.DataMapValueRemover

data class JigsawStructureModifier(
    val extraDepth: Int,
    val extraDistanceFromCenter: Int
) {
    companion object {
        @JvmField
        val CODEC: Codec<JigsawStructureModifier> = RecordCodecBuilder.create {
            it.group(
                Codec.intRange(0, 20).optionalFieldOf("extra_depth", 0).forGetter(JigsawStructureModifier::extraDepth),
                Codec.intRange(0, 64).optionalFieldOf("extra_distance_from_center", 0).forGetter(JigsawStructureModifier::extraDistanceFromCenter),
            ).apply(it, ::JigsawStructureModifier)
        }

        @JvmField
        val DATA_MAP: AdvancedDataMapType<Structure, JigsawStructureModifier, DataMapValueRemover.Default<JigsawStructureModifier, Structure>> = AdvancedDataMapType.builder(
            WitcheryVillages.identifier("jigsaw_structure_modifier"),
            Registries.STRUCTURE,
            CODEC,
        ).merger { _, _, modifierA, _, modifierB ->
            JigsawStructureModifier(
                modifierA.extraDepth + modifierB.extraDepth,
                modifierA.extraDistanceFromCenter - modifierB.extraDistanceFromCenter,
            )
        }.build()

        @JvmStatic
        fun modifier(original: JigsawStructure): JigsawStructureModifier? {
            val registryAccess = globalServer?.registryAccess() ?: return null
            val registry = registryAccess.registryOrThrow(Registries.STRUCTURE)

            val holder = registry.wrapAsHolder(original)

            if (holder.kind() != Holder.Kind.REFERENCE) {
                return null
            }

            return holder.getData(DATA_MAP)
        }
    }
}
