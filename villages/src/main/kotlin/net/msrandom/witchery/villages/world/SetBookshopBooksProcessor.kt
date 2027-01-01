package net.msrandom.witchery.villages.world

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.WorldGenRegion
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.msrandom.witchery.villages.WitcheryVillages

class SetBookshopBooksProcessor(
    val lootTable: ResourceKey<LootTable>,
) : StructureProcessor() {
    override fun getType() = TYPE

    override fun process(
        level: LevelReader,
        offset: BlockPos,
        pos: BlockPos,
        info: StructureTemplate.StructureBlockInfo,
        relativeInfo: StructureTemplate.StructureBlockInfo,
        placementSettings: StructurePlaceSettings,
        template: StructureTemplate?,
    ): StructureTemplate.StructureBlockInfo? {
        // TODO Lectern
        return relativeInfo
    }

    override fun processEntity(
        world: LevelReader,
        seedPos: BlockPos,
        rawEntityInfo: StructureTemplate.StructureEntityInfo,
        entityInfo: StructureTemplate.StructureEntityInfo,
        placementSettings: StructurePlaceSettings,
        template: StructureTemplate,
    ): StructureTemplate.StructureEntityInfo {
        val id = EntityType.ITEM_FRAME.builtInRegistryHolder().key().location()

        if (ResourceLocation.tryParse(entityInfo.nbt.getString("id")) != id) {
            return super.processEntity(world, seedPos, rawEntityInfo, entityInfo, placementSettings, template)
        }

        val level = (world as ServerLevelAccessor).level
        val lootTable = level.server.reloadableRegistries().getLootTable(lootTable)

        val item = lootTable.getRandomItems(
            LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, entityInfo.pos)
                .create(LootContextParamSets.CHEST)
        ).firstOrNull() ?: return super.processEntity(world, seedPos, rawEntityInfo, entityInfo, placementSettings, template)

        return StructureTemplate.StructureEntityInfo(
            entityInfo.pos,
            entityInfo.blockPos,
            entityInfo.nbt.copy().apply {
                put("Item", item.save(world.registryAccess()))
            }
        )
    }

    companion object {
        private val CODEC = ResourceKey
            .codec(Registries.LOOT_TABLE)
            .fieldOf("loot_table")
            .xmap(::SetBookshopBooksProcessor, SetBookshopBooksProcessor::lootTable)

        val TYPE = StructureProcessorType(::CODEC)
    }
}
