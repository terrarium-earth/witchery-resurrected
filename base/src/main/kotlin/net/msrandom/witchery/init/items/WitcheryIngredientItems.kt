package net.msrandom.witchery.init.items

import net.minecraft.core.component.DataComponents
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.component.Tool
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.item.*
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.util.getValue

object WitcheryIngredientItems :
    ItemContentRegistrar(WitcheryResurrected.MOD_ID) {
    private val defaultProperties = Item.Properties()

    @JvmStatic
    val BONE_NEEDLE by registerItem("bone_needle", ::BoneNeedleItem)

    @JvmStatic
    val BROOM by register("broom") {
        Item(
            Item.Properties().component(DataComponents.TOOL, ItemEnchantedBroom.tool())
        )
    }

    @JvmStatic
    val ENCHANTED_BROOM by register("enchanted_broom") {
        ItemEnchantedBroom(
            Item.Properties()
                .rarity(Rarity.EPIC)
                .stacksTo(1)
                .component(DataComponents.TOOL, ItemEnchantedBroom.tool())
        )
    }

    @JvmStatic
    val ATTUNED_STONE by registerItem("attuned_stone")

    @JvmStatic
    val CHARGED_ATTUNED_STONE by register("charged_attuned_stone") { ItemChargedAttunedStone(defaultProperties) }

    @JvmStatic
    val WAYSTONE by registerItem("waystone")

    @JvmStatic
    val boundWaystone by register("bound_waystone") { ItemBoundWaystone(Item.Properties().rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val bloodedWaystone by register("blooded_waystone") {
        ItemBloodedWaystone(
            Item.Properties().rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val mutandis by register("mutandis") { ItemMutandis(false, defaultProperties) }

    @JvmStatic
    val mutandisExtremis by register("mutandis_extremis") { ItemMutandis(true, defaultProperties) }

    @JvmStatic
    val QUICKLIME by register("quicklime") { ItemQuicklime(defaultProperties) }

    @JvmStatic
    val GYPSUM by registerItem("gypsum")

    @JvmStatic
    val WOOD_ASH by registerItem("wood_ash")

    @JvmStatic
    val BELLADONNA by registerItem("belladonna_flower")

    @JvmStatic
    val MANDRAKE_ROOT by registerItem("mandrake_root")

    @JvmStatic
    val BAT_WOOL by registerItem("wool_of_bat")

    @JvmStatic
    val DOG_TONGUE by registerItem("tongue_of_dog")

    @JvmStatic
    val REFINED_EVIL by registerItem("refined_evil")

    @JvmStatic
    val ODD_PORKCHOP by register("odd_porkchop") {
        Item(
            Item.Properties().food(FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build())
        )
    }

    @JvmStatic
    val COOKED_ODD_PORKCHOP by register("cooked_odd_porkchop") {
        Item(
            Item.Properties().food(FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build())
        )
    }

    @JvmStatic
    val DOOR_KEY by register("rowan_door_key") { ItemRowanDoorKey(Item.Properties().stacksTo(1)) }

    @JvmStatic
    val DOOR_KEYRING by register("rowan_keyring") { ItemRowanKeyring(Item.Properties().stacksTo(1)) }

    @JvmStatic
    val ROWAN_BERRIES by register("rowan_berries") {
        Item(
            Item.Properties().food(FoodProperties.Builder().nutrition(1).saturationModifier(6.0f).build())
        )
    }

    @JvmStatic
    val ARTICHOKE by register("water_artichoke_globe") {
        ItemArtichokeGlobe(
            Item.Properties().food(FoodProperties.Builder().nutrition(20).saturationModifier(0f).build())
        )
    }

    @JvmStatic
    val IMPREGNATED_LEATHER by registerItem("impregnated_leather")

    @JvmStatic
    val FUME_FILTER by registerItem("fume_filter")

    @JvmStatic
    val CREEPER_HEART by register("creeper_heart") { ItemCreeperHeart(Item.Properties().rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val FROZEN_HEART by register("frozen_heart") { ItemFrozenHeart(Item.Properties().rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val icyNeedle by registeringItem(::ItemIcyNeedle)

    @JvmStatic
    val ENT_TWIG by registerItem("ent_twig")

    @JvmStatic
    val WORMY_APPLE by register("wormy_apple") { ItemWormyApple(Item.Properties().rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val QUARTZ_SPHERE by registerItem("quartz_sphere")

    @JvmStatic
    val HAPPENSTANCE_OIL by register("happenstance_oil") {
        ItemHappenstanceOil(
            Item.Properties().rarity(Rarity.UNCOMMON)
        )
    }

    @JvmStatic
    val NULL_CATALYST by registerItem("null_catalyst")

    @JvmStatic
    val toeOfFrog by registerItem("toe_of_frog")
}
