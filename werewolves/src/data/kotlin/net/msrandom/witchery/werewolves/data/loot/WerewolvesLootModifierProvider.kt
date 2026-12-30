package net.msrandom.witchery.werewolves.data.loot

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.data.loot.WitcheryLootModifierProvider
import java.util.concurrent.CompletableFuture

class WerewolvesLootModifierProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
) : WitcheryLootModifierProvider(output, registries, WitcheryWerewolves.MOD_ID) {
    override fun start() {
        add(ENTITY_LOOT_TABLE_INJECTS, EntityType<*>::getDefaultLootTable)
        add(BLOCK_LOOT_TABLE_INJECTS, Block::getLootTable)
    }
}
