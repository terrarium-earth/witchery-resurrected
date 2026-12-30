package net.msrandom.witchery.brewing.item

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.getValue

object BrewingItems : ItemContentRegistrar(WitcheryBrewing.MOD_ID) {
    val baseRegistrar = ItemContentRegistrar(WitcheryResurrected.MOD_ID)

    @JvmStatic
    val brew by register("brew") { ItemBrew(Item.Properties().stacksTo(8).rarity(Rarity.COMMON)) }

    @JvmStatic
    val splashBrew by register("splash_brew") { ItemSplashBrew(Item.Properties().stacksTo(8).rarity(Rarity.COMMON), false) }

    @JvmStatic
    val lingeringBrew by register("lingering_brew") { ItemSplashBrew(Item.Properties().stacksTo(8).rarity(Rarity.COMMON), true) }

    @JvmStatic
    val combustionBrew by register("combustion_brew") { ItemCombustionBrew(Item.Properties()) }

    @JvmStatic
    val endlessWaterBrew by register("endless_water_brew") { ItemEndlessWaterBrew(Item.Properties().stacksTo(1)) }

    @JvmStatic
    val brewBag by baseRegistrar.register("brew_bag") { ItemBrewBag(Item.Properties().stacksTo(1)) }

    @JvmStatic
    val witchesBrewsBook by register("witches_brews_book") { ItemWitchesBrewsBook(Item.Properties()) }

    @JvmStatic
    val playerCompass by register("player_compass") { ItemPlayerCompass(Item.Properties().stacksTo(1)) }

    @JvmStatic
    val brewComponentPouch by baseRegistrar.register("component_pouch") { ComponentPouchItem(Item.Properties().stacksTo(1)) }

    private val leonardsUrnsImpl = (1..4).map { register("leonards_urn_$it") { ItemLeonardUrn(Item.Properties().stacksTo(1).rarity(Rarity.EPIC), it) } }

    @JvmStatic
    val leonardsUrns
        get() = leonardsUrnsImpl.map { it.get() }
}
