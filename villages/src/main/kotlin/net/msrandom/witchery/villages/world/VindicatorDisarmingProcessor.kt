package net.msrandom.witchery.villages.world

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate

class VindicatorDisarmingProcessor : StructureProcessor() {
    override fun getType(): StructureProcessorType<*> {
        TODO("Not yet implemented")
    }

    // TODO Doesn't work
    override fun processEntity(
        world: LevelReader,
        seedPos: BlockPos,
        rawEntityInfo: StructureTemplate.StructureEntityInfo,
        entityInfo: StructureTemplate.StructureEntityInfo,
        placementSettings: StructurePlaceSettings,
        template: StructureTemplate
    ): StructureTemplate.StructureEntityInfo {
        val entityInfo = super.processEntity(world, seedPos, rawEntityInfo, entityInfo, placementSettings, template)

        val currentId = entityInfo.nbt.getString("id")
        val vindicatorId = EntityType.VINDICATOR.builtInRegistryHolder().key().location().toString()

        if (currentId != vindicatorId) {
            return entityInfo
        }

        return StructureTemplate.StructureEntityInfo(entityInfo.pos, entityInfo.blockPos, entityInfo.nbt.copy().apply {
            remove("HandItems")
        })
    }
}
