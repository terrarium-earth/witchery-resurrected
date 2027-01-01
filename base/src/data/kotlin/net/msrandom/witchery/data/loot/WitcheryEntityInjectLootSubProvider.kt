package net.msrandom.witchery.data.loot

import com.google.gson.GsonBuilder
import com.mojang.authlib.minecraft.MinecraftProfileTexture
import com.mojang.authlib.properties.Property
import com.mojang.authlib.properties.PropertyMap
import com.mojang.authlib.yggdrasil.response.MinecraftTexturesPayload
import com.mojang.util.UUIDTypeAdapter
import net.minecraft.advancements.critereon.EntityEquipmentPredicate
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.ItemPredicate
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.ResolvableProfile
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.world.loot.functions.SetItemGameProfile
import java.net.URI
import java.util.*
import java.util.function.BiConsumer

private val texturesGson = GsonBuilder().registerTypeAdapter(UUID::class.java, UUIDTypeAdapter()).create()

// TODO Use this to filter altar player heads
private val CUSTOM_HEADS = mapOf<EntityType<*>, String>(
    EntityType.STRAY to "78ddf76e555dd5c4aa8a0a5fc584520cd63d489c253de969f7f22f85a9a2d56",
    EntityType.BOGGED to "a3b9003ba2d05562c75119b8a62185c67130e9282f7acbac4bc2824c21eb95d9",
    EntityType.HUSK to "d674c63c8db5f4ca628d69a3b1f8a36e29d8fd775e1a6bdb6cabb4be4db121",
    EntityType.DROWNED to "c3f7ccf61dbc3f9fe9a6333cde0c0e14399eb2eea71d34cf223b3ace22051",
)

private fun customHeadSkinUri(id: String) = URI(
    "https",
    "textures.minecraft.net",
    "texture/$id",
    null,
)

private fun customHeadTexturesPayload(id: String): MinecraftTexturesPayload {
    val url = customHeadSkinUri(id).toString()

    val texture = MinecraftProfileTexture(url, emptyMap())

    return MinecraftTexturesPayload(
        0,
        null,
        null,
        false,
        mapOf(MinecraftProfileTexture.Type.SKIN to texture),
    )
}

private fun encodeCustomHead(id: String): ResolvableProfile {
    val payload = customHeadTexturesPayload(id)

    val jsonString = texturesGson.toJson(payload)
    val encodedString = Base64.getEncoder().encodeToString(jsonString.encodeToByteArray())

    val properties = PropertyMap()
    properties.put("textures", Property("", encodedString))

    return ResolvableProfile(
        Optional.empty(),
        Optional.empty(),
        properties,
    )
}

private fun encodeCustomHead(entityType: EntityType<*>): ResolvableProfile =
    encodeCustomHead(CUSTOM_HEADS.getValue(entityType))

fun dogTongueLootPool(looting: Holder<Enchantment>): LootPool.Builder = LootPool.lootPool().add(
    LootItem
        .lootTableItem(WitcheryIngredientItems.DOG_TONGUE)
        .`when`(
            conditionalChanceCondition(
                arthanaCondition,
                Optional.of(looting),
                0.75f,
                0.33f,
            )
        )
)

private val ZOMBIFIED_REDUCED_SPECTRAL_DUST_LOOT_INJECT: ResourceKey<LootTable> = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryResurrected.identifier("entity_injects/zombified_reduced_spectral_dust"),
)

private val SKELETAL_REDUCED_SPECTRAL_DUST_LOOT_INJECT: ResourceKey<LootTable> = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryResurrected.identifier("entity_injects/skeletal_reduced_spectral_dust")
)

private val SKELETAL_SPECTRAL_DUST_INJECT = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryResurrected.identifier("entity_injects/skeletal_spectral_dust"),
)

private val ZOMBIFIED_SPECTRAL_DUST_INJECT = ResourceKey.create(
    Registries.LOOT_TABLE,
    WitcheryResurrected.identifier("entity_injects/zombified_spectral_dust"),
)

internal val ENTITY_LOOT_TABLE_INJECTS = mapOf<() -> EntityType<*>, ResourceKey<LootTable>>(
    EntityType<*>::CREEPER to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("entity_injects/creeper"),
    ),
    EntityType<*>::BAT to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("entity_injects/wool_of_bat"),
    ),
    EntityType<*>::WOLF to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("entity_injects/wolf"),
    ),
    EntityType<*>::FOX to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("entity_injects/fox"),
    ),
    EntityType<*>::PLAYER to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("entity_injects/player_head"),
    ),
    EntityType<*>::SKELETON to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("entity_injects/skeleton"),
    ),
    EntityType<*>::FROG to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("entity_injects/frog"),
    ),
    EntityType<*>::BOGGED to SKELETAL_REDUCED_SPECTRAL_DUST_LOOT_INJECT,
    EntityType<*>::STRAY to SKELETAL_REDUCED_SPECTRAL_DUST_LOOT_INJECT,
    EntityType<*>::WITHER_SKELETON to SKELETAL_SPECTRAL_DUST_INJECT,
    EntityType<*>::SKELETON_HORSE to SKELETAL_SPECTRAL_DUST_INJECT,
    EntityType<*>::ZOMBIE to ResourceKey.create(
        Registries.LOOT_TABLE,
        WitcheryResurrected.identifier("entity_injects/zombie"),
    ),
    EntityType<*>::HUSK to ZOMBIFIED_REDUCED_SPECTRAL_DUST_LOOT_INJECT,
    EntityType<*>::DROWNED to ZOMBIFIED_REDUCED_SPECTRAL_DUST_LOOT_INJECT,
    EntityType<*>::ZOMBIE_VILLAGER to ZOMBIFIED_REDUCED_SPECTRAL_DUST_LOOT_INJECT,
    EntityType<*>::ZOMBIFIED_PIGLIN to ZOMBIFIED_SPECTRAL_DUST_INJECT,
    EntityType<*>::ZOGLIN to ZOMBIFIED_SPECTRAL_DUST_INJECT,
    EntityType<*>::ZOMBIE_HORSE to ZOMBIFIED_SPECTRAL_DUST_INJECT,
)

val arthanaCondition: LootItemCondition.Builder
    get() = LootItemEntityPropertyCondition.hasProperties(
        LootContext.EntityTarget.DIRECT_ATTACKER,
        EntityPredicate.Builder.entity()
            .equipment(
                EntityEquipmentPredicate
                    .Builder
                    .equipment()
                    .mainhand(ItemPredicate.Builder.item().of(WitcheryGeneralItems.arthana))
            )
    )

fun headDrop(registries: HolderLookup.Provider, item: ItemLike, chance: Float): LootPoolSingletonContainer.Builder<*> =
    LootItem.lootTableItem(item)
        .`when`(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(registries, chance, chance))

class WitcheryEntityInjectLootSubProvider(registries: HolderLookup.Provider) :
    EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries), LootTableInjectionProvider<EntityType<*>> {
    override val generator = WitcheryLootTableInjectionGenerator(this)
    override val requiredEntries get() = ENTITY_LOOT_TABLE_INJECTS

    override fun generate(output: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) = generator.generate(output)
    override fun add(entry: EntityType<*>, table: LootTable.Builder) = generator.add(entry, table)

    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val looting = enchantments.getOrThrow(Enchantments.LOOTING)

        add(
            EntityType.CREEPER, LootTable.lootTable().withPool(
                LootPool.lootPool().`when`(arthanaCondition).add(
                    headDrop(registries, Items.CREEPER_HEAD, 0.01f)
                        .otherwise(
                            LootItem.lootTableItem(WitcheryIngredientItems.CREEPER_HEART).`when`(
                                conditionalChanceCondition(
                                    arthanaCondition,
                                    LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                                        registries,
                                        0.08f,
                                        0.08f,
                                    ),
                                    LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                                        registries,
                                        0.02f,
                                        0.02f,
                                    ),
                                )
                            )
                        )
                )
            )
        )

        add(
            EntityType.BAT, LootTable.lootTable().withPool(
                LootPool.lootPool().add(
                    LootItem
                        .lootTableItem(WitcheryIngredientItems.BAT_WOOL)
                        .`when`(
                            conditionalChanceCondition(
                                arthanaCondition,
                                Optional.of(looting),
                                0.75f,
                                0.33f,
                            )
                        )
                )
            )
        )

        add(
            EntityType.PLAYER, LootTable.lootTable().withPool(
                LootPool.lootPool().add(
                    LootItem
                        .lootTableItem(Items.PLAYER_HEAD)
                        .`when`(arthanaCondition)
                        .`when`(
                            LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                                registries,
                                0.1f,
                                0.05f,
                            )
                        )
                        .apply(LootItemConditionalFunction.simpleBuilder {
                            SetItemGameProfile(it)
                        })
                )
            )
        )

        add(EntityType.WOLF, LootTable.lootTable().withPool(dogTongueLootPool(looting)))
        add(EntityType.FOX, LootTable.lootTable().withPool(dogTongueLootPool(looting)))

        add(
            EntityType.FROG, LootTable.lootTable().withPool(
                LootPool.lootPool().add(
                    LootItem
                        .lootTableItem(WitcheryIngredientItems.toeOfFrog)
                        .`when`(
                            conditionalChanceCondition(
                                arthanaCondition,
                                Optional.of(looting),
                                0.5f,
                                0.33f,
                            )
                        )
                )
            )
        )
        add(EntityType.FROG, LootTable.lootTable().withPool(dogTongueLootPool(looting)))

        val skeletonSpectralDustDrop = LootItem.lootTableItem(WitcheryGeneralItems.spectralDust)
            .`when`(
                LootItemRandomChanceWithEnchantedBonusCondition
                    .randomChanceAndLootingBoost(
                        registries,
                        0.04f,
                        0.04f,
                    )
            )

        val skeletonSpectralDustTable = LootTable.lootTable().withPool(LootPool.lootPool().add(skeletonSpectralDustDrop))

        val skeletonReducedDustDrop = LootTable.lootTable()
            .withPool(
                LootPool
                    .lootPool()
                    .`when`(arthanaCondition)
                    .add(
                        LootItem.lootTableItem(WitcheryGeneralItems.spectralDust)
                            .`when` {
                                LootItemRandomChanceWithEnchantedBonusCondition(
                                    0.038f,
                                    LevelBasedValue.lookup(
                                        listOf(
                                            0.072f,
                                            0.102f,
                                            0.128f,
                                            0.15f,
                                            0.168f,
                                        ),
                                        LevelBasedValue.constant(0.182f),
                                    ),
                                    looting,
                                )
                            },
                    )
            )

        val zombieSpectralDustDrop = LootItem.lootTableItem(WitcheryGeneralItems.spectralDust)
            .`when`(
                LootItemRandomChanceWithEnchantedBonusCondition
                    .randomChanceAndLootingBoost(
                        registries,
                        0.03f,
                        0.03f,
                    )
            )

        val zombieSpectralDustTable = LootTable.lootTable().withPool(LootPool.lootPool().add(zombieSpectralDustDrop))

        val zombieReducedDustDrop = LootTable.lootTable()
            .withPool(
                LootPool
                    .lootPool()
                    .`when`(arthanaCondition)
                    .add(
                        LootItem.lootTableItem(WitcheryGeneralItems.spectralDust)
                            .`when` {
                                LootItemRandomChanceWithEnchantedBonusCondition(
                                    0.0294f,
                                    LevelBasedValue.lookup(
                                        listOf(
                                            0.0576f,
                                            0.0846f,
                                            0.1104f,
                                            0.135f,
                                            0.1584f,
                                        ),
                                        LevelBasedValue.constant(0.1806f),
                                    ),
                                    looting,
                                )
                            },
                    )
            )

        add(
            EntityType.SKELETON,
            LootTable.lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .`when`(arthanaCondition)
                        .add(
                            headDrop(registries, Items.SKELETON_SKULL, 0.05f)
                                .otherwise(skeletonSpectralDustDrop)
                        )
                )
        )

        add(
            EntityType.STRAY,
            LootTable.lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .`when`(arthanaCondition)
                        .add(
                            headDrop(registries, Items.SKELETON_SKULL, 0.05f)
                                .otherwise(skeletonSpectralDustDrop)
                        )
                )
        )

        add(EntityType.WITHER_SKELETON, skeletonSpectralDustTable)
        add(EntityType.STRAY, skeletonReducedDustDrop)

        add(
            EntityType.ZOMBIE,
            LootTable.lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .`when`(arthanaCondition)
                        .add(headDrop(registries, Items.ZOMBIE_HEAD, 0.02f).otherwise(zombieSpectralDustDrop))
                )
        )

        add(EntityType.HUSK, zombieReducedDustDrop)

        add(EntityType.ZOMBIFIED_PIGLIN, zombieSpectralDustTable)
    }
}
