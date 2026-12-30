package net.msrandom.witchery.vampires.data.loot

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.advancements.critereon.SlotsPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentPredicate
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.inventory.SlotRange
import net.minecraft.world.inventory.SlotRanges
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.msrandom.witchery.data.loot.LootTableInjectionProvider
import net.msrandom.witchery.data.loot.WitcheryLootTableInjectionGenerator
import net.msrandom.witchery.vampires.item.UnfilledObservationsOfAnImmortalPredicate
import net.msrandom.witchery.vampires.item.VampireItems
import java.util.function.BiConsumer

private val MOB_TORN_PAGE = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryVampires.identifier("entity_injects/mob_torn_page"),
)

private val VILLAGER_TORN_PAGE = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryVampires.identifier("entity_injects/villager_torn_page"),
)

@JvmField
val BOSS_TORN_PAGE: ResourceKey<LootTable> = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryVampires.identifier("entity_injects/boss_torn_page"),
)

@JvmField
val UNDEAD_TORN_PAGE: ResourceKey<LootTable> = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryVampires.identifier("entity_injects/undead_torn_page"),
)

private val INJECTS = mapOf<() -> EntityType<*>, ResourceKey<LootTable>>(
    { EntityType.ZOMBIFIED_PIGLIN } to MOB_TORN_PAGE,
    { EntityType.ENDERMAN } to MOB_TORN_PAGE,
    { EntityType.VILLAGER } to VILLAGER_TORN_PAGE, // TODO (villages) Village guard
    { EntityType.WANDERING_TRADER } to VILLAGER_TORN_PAGE,
)

private val bookPredicate = ItemPredicate.Builder.item()
    .of(VampireItems.immortalObservationsBook)
    .withSubPredicate(UnfilledObservationsOfAnImmortalPredicate.TYPE, UnfilledObservationsOfAnImmortalPredicate)
    .build()

private val hasBook = AnyOfCondition.anyOf(
    LootItemEntityPropertyCondition.hasProperties(
        LootContext.EntityTarget.ATTACKER,
        EntityPredicate.Builder
            .entity()
            .of(EntityType.PLAYER)
            .slots(SlotsPredicate(mapOf(SlotRanges.nameToIds("inventory.*") to bookPredicate)))
    ),
    LootItemEntityPropertyCondition.hasProperties(
        LootContext.EntityTarget.ATTACKER,
        EntityPredicate.Builder
            .entity()
            .of(EntityType.PLAYER)
            .slots(SlotsPredicate(mapOf(SlotRanges.nameToIds("hotbar.*") to bookPredicate)))
    ),
    LootItemEntityPropertyCondition.hasProperties(
        LootContext.EntityTarget.ATTACKER,
        EntityPredicate.Builder
            .entity()
            .of(EntityType.PLAYER)
            .slots(SlotsPredicate(mapOf(SlotRanges.nameToIds("weapon.offhand") to bookPredicate)))
    )
)

class VampiresTornPageSubProvider(
    registries: HolderLookup.Provider,
) : EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries), LootTableInjectionProvider<EntityType<*>> {
    override val generator = WitcheryLootTableInjectionGenerator(this)
    override val requiredEntries get() = INJECTS

    override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
        generator.generate(output)

        output.accept(
            BOSS_TORN_PAGE,
            LootTable.lootTable()
                .withPool(
                    LootPool.lootPool()
                        .add(LootItem.lootTableItem(VampireItems.tornPage))
                        .`when`(hasBook)
                )
        )

        output.accept(
            UNDEAD_TORN_PAGE,
            LootTable.lootTable()
                .withPool(
                    LootPool.lootPool()
                        .add(LootItem.lootTableItem(VampireItems.tornPage))
                        .`when`(LootItemRandomChanceCondition.randomChance(0.02f))
                        .`when`(hasBook)
                )
        )
    }

    override fun add(entry: EntityType<*>, table: LootTable.Builder) = generator.add(entry, table)

    override fun generate() {
        add(
            EntityType.ENDERMAN,
            LootTable.lootTable()
                .withPool(
                    LootPool.lootPool()
                        .add(LootItem.lootTableItem(VampireItems.tornPage))
                        .`when`(LootItemRandomChanceCondition.randomChance(0.09f))
                        .`when`(hasBook)
                )
        )

        add(
            EntityType.VILLAGER,
            LootTable.lootTable()
                .withPool(
                    LootPool.lootPool()
                        .add(LootItem.lootTableItem(VampireItems.tornPage))
                        .`when`(LootItemRandomChanceCondition.randomChance(0.1f))
                        .`when`(hasBook)
                )
        )
    }
}
