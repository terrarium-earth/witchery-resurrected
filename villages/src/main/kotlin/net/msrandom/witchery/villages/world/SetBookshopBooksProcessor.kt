package net.msrandom.witchery.villages.world

import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
import net.minecraft.world.level.storage.loot.LootTable

class SetBookshopBooksProcessor(
    val lootTable: ResourceKey<LootTable>,
) : StructureProcessor() {
    override fun getType(): StructureProcessorType<*> {
        TODO("Not yet implemented")
    }

    override fun processEntity(
        world: LevelReader,
        seedPos: BlockPos,
        rawEntityInfo: StructureTemplate.StructureEntityInfo,
        entityInfo: StructureTemplate.StructureEntityInfo,
        placementSettings: StructurePlaceSettings,
        template: StructureTemplate
    ): StructureTemplate.StructureEntityInfo {
        return super.processEntity(world, seedPos, rawEntityInfo, entityInfo, placementSettings, template)
    }
}
