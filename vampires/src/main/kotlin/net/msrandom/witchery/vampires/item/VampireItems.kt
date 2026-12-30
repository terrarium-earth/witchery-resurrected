package net.msrandom.witchery.vampires.item

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.component.Tool
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.item.ItemStew
import net.msrandom.witchery.util.getValue

object VampireItems : ItemContentRegistrar(WitcheryVampires.MOD_ID) {
    @JvmStatic
    val immortalObservationsBook by registerItem("immortals_observations_book", ::ItemImmortalObservationsBook)

    @JvmStatic
    val sunGrenade by register("sun_grenade") { ItemSunGrenade(Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val tornPage by registeringItem

    @JvmStatic
    val glassGoblet by register("glass_goblet") { ItemGlassGoblet(Item.Properties().stacksTo(1), false) }

    @JvmStatic
    val fullGlassGoblet by register("full_glass_goblet") { ItemGlassGoblet(Item.Properties().stacksTo(1), true) }

    @JvmStatic
    val sheathedCaneSword by register("cane_sword") {
        ItemCaneSword(
            true,
            Item.Properties()
                .rarity(Rarity.RARE)
                .attributes(ItemCaneSword.createSheathedAttributes()),
            Tool(listOf(), 1f, 4),
        )
    }

    @JvmStatic
    val drawnCaneSword by register("drawn_cane_sword") {
        ItemCaneSword(
            false,
            Item.Properties()
                .rarity(Rarity.RARE)
                .attributes(SwordItem.createAttributes(CaneSwordTier, 3, -2.4f)),
            SwordItem.createToolProperties(),
        )
    }

    @JvmStatic
    val meatyStew by register("meaty_stew") {
        ItemStew(
            Item.Properties().food(FoodProperties.Builder().nutrition(12).saturationModifier(1.0f).build())
        )
    }

    @JvmStatic
    val rawMeatyStew by register("raw_meaty_stew") {
        ItemStew(
            Item.Properties().food(FoodProperties.Builder().nutrition(1).saturationModifier(0.1f).build())
        )
    }

    @JvmStatic
    val stake by register("stake") { Item(Item.Properties().stacksTo(1)) }

    @JvmStatic
    val wovenCruor by register("woven_cruor") { Item(Item.Properties()) }

    @JvmStatic
    val vampireTopHat by register("vampire_top_hat") {
        ItemVampireClothes(
            VampireArmorMaterials.MASCULINE_VAMPIRE_CLOTHES,
            ItemVampireClothes.ArmorSetKind.MASCULINE,
            ArmorItem.Type.HELMET,
        )
    }

    @JvmStatic
    val vampireVeilHat by register("vampire_veil_hat") {
        ItemVampireClothes(
            VampireArmorMaterials.FEMININE_VAMPIRE_CLOTHES,
            ItemVampireClothes.ArmorSetKind.FEMININE,
            ArmorItem.Type.HELMET,
        )
    }

    @JvmStatic
    val vampireHelmet by register("vampire_helmet") {
        ItemVampireClothes(
            VampireArmorMaterials.METALLIC_VAMPIRE_ARMOR,
            ItemVampireClothes.ArmorSetKind.METALLIC,
            ArmorItem.Type.HELMET,
        )
    }

    @JvmStatic
    val vampireWaistCoat by register("vampire_waist_coat") {
        ItemVampireClothes(
            VampireArmorMaterials.MASCULINE_VAMPIRE_CLOTHES,
            ItemVampireClothes.ArmorSetKind.MASCULINE,
            ArmorItem.Type.CHESTPLATE,
        )
    }

    @JvmStatic
    val vampireCorset by register("vampire_corset") {
        ItemVampireClothes(
            VampireArmorMaterials.FEMININE_VAMPIRE_CLOTHES,
            ItemVampireClothes.ArmorSetKind.FEMININE,
            ArmorItem.Type.CHESTPLATE,
        )
    }

    @JvmStatic
    val vampireChestplate by register("vampire_chestplate") {
        ItemVampireClothes(
            VampireArmorMaterials.METALLIC_VAMPIRE_ARMOR,
            ItemVampireClothes.ArmorSetKind.METALLIC,
            ArmorItem.Type.CHESTPLATE,
        )
    }

    @JvmStatic
    val vampirePants by register("vampire_pants") {
        ItemVampireClothes(
            VampireArmorMaterials.MASCULINE_PANTS_VAMPIRE_CLOTHES,
            ItemVampireClothes.ArmorSetKind.MASCULINE,
            ArmorItem.Type.LEGGINGS,
        )
    }

    @JvmStatic
    val vampireSkirt by register("vampire_skirt") {
        ItemVampireClothes(
            VampireArmorMaterials.FEMININE_VAMPIRE_CLOTHES,
            ItemVampireClothes.ArmorSetKind.FEMININE,
            ArmorItem.Type.LEGGINGS,
        )
    }

    @JvmStatic
    val vampireLeggings by register("vampire_leggings") {
        ItemVampireClothes(
            VampireArmorMaterials.METALLIC_VAMPIRE_ARMOR,
            ItemVampireClothes.ArmorSetKind.METALLIC,
            ArmorItem.Type.LEGGINGS,
        )
    }

    @JvmStatic
    val vampireShoes by register("vampire_shoes") {
        ItemVampireClothes(
            VampireArmorMaterials.MASCULINE_VAMPIRE_CLOTHES,
            ItemVampireClothes.ArmorSetKind.MASCULINE,
            ArmorItem.Type.BOOTS,
        )
    }

    @JvmStatic
    val vampireHeels by register("vampire_heels") {
        ItemVampireClothes(
            VampireArmorMaterials.FEMININE_VAMPIRE_CLOTHES,
            ItemVampireClothes.ArmorSetKind.FEMININE,
            ArmorItem.Type.BOOTS,
        )
    }

    @JvmStatic
    val vampireBoots by register("vampire_boots") {
        ItemVampireClothes(
            VampireArmorMaterials.METALLIC_VAMPIRE_ARMOR,
            ItemVampireClothes.ArmorSetKind.METALLIC,
            ArmorItem.Type.BOOTS,
        )
    }
}
