package net.msrandom.witchery.symbology.item

import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.world.item.Item
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.items.WitcheryBookItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.Rarity
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.item.WitcheryItemBook

object SymbologyItems : ItemContentRegistrar(WitcherySymbology.MOD_ID) {
    @JvmStatic
    val symbologyBook by register("symbology_book") {
        WitcheryItemBook(Item.Properties())
    }

    @JvmStatic
    val mysticBranch by register("mystic_branch") {
        ItemMysticBranch(Item.Properties().stacksTo(1).rarity(Rarity.RARE))
    }
}
