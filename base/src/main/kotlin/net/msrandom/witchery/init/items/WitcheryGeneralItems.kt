package net.msrandom.witchery.init.items

import net.minecraft.world.item.*
import net.minecraft.world.level.block.Blocks
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.WitcheryResurrected.Companion.ITEM_REGISTERS
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.item.*
import net.msrandom.witchery.item.ItemCircleTalisman.Companion.getWithCircles
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.getValue

const val CREATIVE_MOD_TAB_DESCRIPTION_ID = "itemGroup.${WitcheryResurrected.MOD_ID}"

val CREATIVE_MODE_TAB: CreativeModeTab =
    CreativeModeTab.builder().title(CREATIVE_MOD_TAB_DESCRIPTION_ID.asTranslated).icon {
        WitcheryGeneralItems.tabIcon
    }.displayItems { _, output ->
        for (registrar in ITEM_REGISTERS + WitcheryWoodTypes.itemRegistrar) {
            for (item in registrar.entries) {
                if (item == WitcheryIngredientItems.boundWaystone || item == WitcheryIngredientItems.bloodedWaystone) {
                    continue
                }

                output.accept(item)

                if (item == WitcheryGeneralItems.CIRCLE_TALISMAN) {
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualSmall(WitcheryBlocks.GLYPH_RITUAL)))
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualSmall(WitcheryBlocks.GLYPH_OTHERWHERE)))
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualSmall(WitcheryBlocks.GLYPH_INFERNAL)))
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualMedium(WitcheryBlocks.GLYPH_RITUAL)))
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualMedium(WitcheryBlocks.GLYPH_OTHERWHERE)))
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualMedium(WitcheryBlocks.GLYPH_INFERNAL)))
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualBig(WitcheryBlocks.GLYPH_RITUAL)))
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualBig(WitcheryBlocks.GLYPH_OTHERWHERE)))
                    output.accept(getWithCircles(ItemStack(item), RitualCircle.ritualBig(WitcheryBlocks.GLYPH_INFERNAL)))
                }
            }
        }
    }.build()

object WitcheryGeneralItems : ItemContentRegistrar(WitcheryResurrected.MOD_ID) {
    val tabIcon get() = ItemStack(WitcheryIngredientItems.ENCHANTED_BROOM)

    @JvmStatic
    val TAGLOCK_KIT by register("taglock_kit", { ItemTaglockKit(false, Item.Properties().stacksTo(16)) })

    @JvmStatic
    val BOUND_TAGLOCK_KIT by register("bound_taglock_kit", { ItemTaglockKit(true, Item.Properties().stacksTo(16)) })

    @JvmStatic
    val boline by register("boline") {
        ItemBoline(
            Tiers.IRON,
            Item.Properties()
                .rarity(Rarity.UNCOMMON)
                .attributes(ItemBoline.createAttributes(Tiers.WOOD, 3.0)),
        )
    }

    @JvmStatic
    val arthana by register("arthana") {
        ArthanaItem(
            WitcheryTiers.ArthanaTier,
            Item.Properties()
                .rarity(Rarity.UNCOMMON)
                .attributes(SwordItem.createAttributes(Tiers.GOLD, 3, -2.4f))
        )
    }

    @JvmStatic
    val spearOfTheHuntsman by
        register(
            "spear_of_the_huntsman"
        ) {
            ItemHuntsmanSpear(
                WitcheryTiers.SpearOfTheHuntsmanTier,
                properties = Item.Properties()
                    .rarity(Rarity.EPIC)
                    .attributes(ItemHuntsmanSpear.createAttributes(Tiers.WOOD, 5f))
            )
        }

    @JvmStatic
    val CIRCLE_TALISMAN by
        register("circle_talisman") { ItemCircleTalisman(Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)) }

    @JvmStatic
    val DIVINER_WATER by
        register(
            "water_diviner",
            {
                ItemDiviner(
                    Blocks.WATER,
                    Item.Properties()
                        .stacksTo(1)
                        .durability(50)
                        .rarity(Rarity.UNCOMMON)
                )
            })

    @JvmStatic
    val DIVINER_LAVA by register(
        "lava_diviner",
        {
            ItemDiviner(
                Blocks.LAVA,
                Item.Properties()
                    .stacksTo(1)
                    .durability(50)
                    .rarity(Rarity.UNCOMMON)
            )
        })

    @JvmStatic
    val polynesiaCharm by
        register("polynesia_charm") { ItemPolynesiaCharm(Item.Properties().durability(50).rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val devilTongueCharm by
        register("devils_tongue_charm") { ItemPolynesiaCharm(Item.Properties().durability(50).rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val CREATIVE_MEDALLION by
        register("creative_medallion") { ItemCreativeMedallion(Item.Properties().stacksTo(1).rarity(Rarity.EPIC)) }

    @JvmStatic
    val SOFT_CLAY_JAR by registerItem("soft_clay_jar")

    @JvmStatic
    val CLAY_JAR by registerItem("clay_jar")

    @JvmStatic
    val biomeNote by registeringItem(::ItemBiomeNote)

    @JvmStatic
    val anointingPaste by registeringItem(::ItemAnointingPaste)

    @JvmStatic
    val treefydSeeds by registeringItem(::ItemTreefydSeeds)

    @JvmStatic
    val spectralDust by registeringItem

    @JvmStatic
    val subduedSpirit by registeringItem(::ItemSubduedSpirit)
}
