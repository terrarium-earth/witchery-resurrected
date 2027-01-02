package net.msrandom.witchery.tags

import net.minecraft.core.registries.Registries
import net.minecraft.tags.BlockTags
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.WitcheryResurrected

// TODO Split into multiple files
object WitcheryTags {
    // Items
    @JvmField
    val FUMES: TagKey<Item> = TagKey.create(Registries.ITEM, WitcheryResurrected.identifier("fumes"))

    @JvmField
    val SWEET_BERRIES: TagKey<Item> = TagKey.create(Registries.ITEM, WitcheryResurrected.identifier("sweet_berries"))

    @JvmField
    val RESPECTS_INVISIBILITY: TagKey<Item> = TagKey.create(Registries.ITEM, WitcheryResurrected.identifier("respects_invisibility"))

    // Blocks
    @JvmField
    val SWEET_BERRY_BUSH: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("sweet_berries"))

    @JvmField
    val CAN_BE_TRAPPED_PLANT_ITEM: TagKey<Item> = TagKey.create(Registries.ITEM, WitcheryResurrected.identifier("can_be_trapped_plant"))

    @JvmField
    val CAN_BE_TRAPPED_PLANT_BLOCK: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("can_be_trapped_plant"))

    @JvmField
    val MAGICAL_LEAVES: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("magical_leaves"))

    @JvmField
    val CAN_BE_REPLACED_BY_CACTUS: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("can_be_replaced_by_cactus"))

    @JvmField
    val CHALK: TagKey<Block> = TagKey.create(Registries.BLOCK, WitcheryResurrected.identifier("chalk"))


    @JvmField
    val REQUIRES_BOLINE_FOR_DROPS: TagKey<Block> = BlockTags.create(WitcheryResurrected.identifier("requires_boline_for_drops"))

    // Damage types
    @JvmField
    val SILVER_DAMAGE: TagKey<DamageType> = TagKey.create(Registries.DAMAGE_TYPE, WitcheryResurrected.identifier("silver"))

    @JvmField
    val DEMONIC_DAMAGE: TagKey<DamageType> = TagKey.create(Registries.DAMAGE_TYPE, WitcheryResurrected.identifier("demonic"))

    @JvmField
    val WOODEN_DAMAGE: TagKey<DamageType> = TagKey.create(Registries.DAMAGE_TYPE, WitcheryResurrected.identifier("wooden"))

    // Entity types
    @JvmField
    val DEMONIC_ENTITY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("demonic"))

    @JvmField
    val DEMON_ENTITY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("demon"))

    @JvmField
    val BANISHABLE_DEMON_ENTITY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("banishable_demon"))

    @JvmField
    val NOT_TAGLOCKABLE: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("not_taglockable"))

    @JvmField
    val CAN_NOT_BE_ENSLAVED: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("can_not_be_enslaved"))

    @JvmField
    val TREEFYD_IGNORE: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("treefyd_ignore"))
}
