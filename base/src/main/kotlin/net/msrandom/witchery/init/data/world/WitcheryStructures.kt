package net.msrandom.witchery.init.data.world

import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.levelgen.structure.StructureType
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.world.gen.structure.WitcheryStructure

object WitcheryStructures {
    const val STRAW_MAN_NAME = "straw_man"

    val BASE_STRAW_MAN_STRUCTURE_NBT = WitcheryResurrected.identifier(STRAW_MAN_NAME)
    val STANDARD_STRAW_MAN_STRUCTURE_NBT: ResourceLocation = BASE_STRAW_MAN_STRUCTURE_NBT.withSuffix("/standard")

    val structureTypeRegistrar = ContentRegistrar(Registries.STRUCTURE_TYPE, WitcheryResurrected.MOD_ID)
    val structurePieceRegistrar = ContentRegistrar(Registries.STRUCTURE_PIECE, WitcheryResurrected.MOD_ID)
    val structureProcessorRegistrar = ContentRegistrar(Registries.STRUCTURE_PROCESSOR, WitcheryResurrected.MOD_ID)

    @JvmStatic
    val simpleStructurePieceType: StructurePieceType by structurePieceRegistrar.register<StructurePieceType>("simple") {
        StructurePieceType(WitcheryStructure::Piece)
    }

    @JvmStatic
    val simpleStructure: StructureType<WitcheryStructure> by structureTypeRegistrar.register("simple") {
        StructureType {
            WitcheryStructure.SIMPLE_CODEC
        }
    }

    @JvmStatic
    val filterEntities: StructureProcessorType<FilterEntitiesStructureProcessor> by structureProcessorRegistrar.register("filter_entities") {
        StructureProcessorType {
            FilterEntitiesStructureProcessor.CODEC
        }
    }
}
