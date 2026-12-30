package net.msrandom.witchery.init.data.world

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.util.valueproviders.FloatProvider
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate

class FilterEntitiesStructureProcessor(val chance: FloatProvider) : StructureProcessor() {
    override fun getType() = WitcheryStructures.filterEntities

    override fun processEntity(
        world: LevelReader,
        seedPos: BlockPos,
        rawEntityInfo: StructureTemplate.StructureEntityInfo,
        entityInfo: StructureTemplate.StructureEntityInfo,
        placementSettings: StructurePlaceSettings,
        template: StructureTemplate,
    ): StructureTemplate.StructureEntityInfo? {
        val random = placementSettings.getRandom(entityInfo.blockPos)
        val chance = chance.sample(random)

        if (random.nextFloat() >= chance) {
            return null
        }

        return super.processEntity(world, seedPos, rawEntityInfo, entityInfo, placementSettings, template)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<FilterEntitiesStructureProcessor> = FloatProvider
            .codec(0f, 1f)
            .fieldOf("chance")
            .xmap(::FilterEntitiesStructureProcessor, FilterEntitiesStructureProcessor::chance)
    }
}
