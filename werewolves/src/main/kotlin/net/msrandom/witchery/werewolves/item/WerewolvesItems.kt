package net.msrandom.witchery.werewolves.item

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.SwordItem
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.util.getValue

object WerewolvesItems : ItemContentRegistrar(WitcheryWerewolves.MOD_ID) {
    @JvmStatic
    val moonCharm by register("moon_charm") { ItemMoonCharm(Item.Properties().durability(49).rarity(Rarity.RARE)) }

    @JvmStatic
    val huntsHorn by register("hunts_horn", { ItemHuntsHorn(Item.Properties().durability(1) )})

    @JvmStatic
    val wolfsbane by register("wolfsbane") { ItemWolfsbane(Item.Properties()) }

    @JvmStatic
    val silverSword by register("silver_sword") {
        SilverSwordItem(
            Item.Properties().attributes(SwordItem.createAttributes(SilverTier, 3, -2.4F))
        )
    }

    @JvmStatic
    val silverDeposits by register("silver_deposits") { Item(Item.Properties()) }
}
