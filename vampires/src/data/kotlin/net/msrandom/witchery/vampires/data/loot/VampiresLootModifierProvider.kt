package net.msrandom.witchery.vampires.data.loot

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition
import net.msrandom.witchery.data.loot.WitcheryLootModifierProvider
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.loot.AddTableLootModifier
import net.neoforged.neoforge.common.loot.LootTableIdCondition
import java.util.concurrent.CompletableFuture

class VampiresLootModifierProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
) : WitcheryLootModifierProvider(output, registries, WitcheryVampires.MOD_ID) {
    override fun start() {
        add(BLOCK_LOOT_TABLE_INJECTS, Block::getLootTable)

        add(
            BOSS_TORN_PAGE.location().path,
            AddTableLootModifier(
                arrayOf(
                    LootItemEntityPropertyCondition
                        .hasProperties(
                            LootContext.EntityTarget.THIS,
                            EntityPredicate.Builder
                                .entity()
                                .of(Tags.EntityTypes.BOSSES),
                        )
                        .build()
                ),
                BOSS_TORN_PAGE,
            ),
        )

        add(
            UNDEAD_TORN_PAGE.location().path,
            AddTableLootModifier(
                arrayOf(
                    AnyOfCondition.anyOf(
                        LootItemEntityPropertyCondition
                            .hasProperties(
                                LootContext.EntityTarget.THIS,
                                EntityPredicate.Builder
                                    .entity()
                                    .of(EntityTypeTags.UNDEAD),
                            ),
                        LootTableIdCondition.builder(EntityType.PILLAGER.defaultLootTable.location()),
                        LootTableIdCondition.builder(EntityType.VINDICATOR.defaultLootTable.location()),
                    ).build()
                ),
                UNDEAD_TORN_PAGE,
            ),
        )
    }
}
