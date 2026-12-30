package net.msrandom.witchery.init.items

import net.minecraft.world.item.Item
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.item.WitcheryItemBook
import net.msrandom.witchery.item.brews.ItemBiomesBook
import net.msrandom.witchery.util.getValue

object WitcheryBookItems : ItemContentRegistrar(WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val CIRCLE_MAGIC_BOOK by register("circle_magic_book") { WitcheryItemBook(Item.Properties()) }

    @JvmStatic
    val KETTLE_BREWING_BOOK by register("kettle_brewing_book") { WitcheryItemBook(Item.Properties()) }

    @JvmStatic
    val biomesBook: Item by register("biomes_book") { ItemBiomesBook(Item.Properties()) }
}
