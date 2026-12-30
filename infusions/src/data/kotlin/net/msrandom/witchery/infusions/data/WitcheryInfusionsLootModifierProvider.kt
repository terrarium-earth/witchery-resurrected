package net.msrandom.witchery.infusions.data

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.data.loot.WitcheryLootModifierProvider
import java.util.concurrent.CompletableFuture

class WitcheryInfusionsLootModifierProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
) : WitcheryLootModifierProvider(output, registries, WitcheryInfusions.MOD_ID) {
    override fun start() {
        add(ENTITY_LOOT_TABLE_INJECTS, EntityType<*>::getDefaultLootTable)
    }
}
