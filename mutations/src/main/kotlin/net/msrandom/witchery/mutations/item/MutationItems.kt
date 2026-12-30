package net.msrandom.witchery.mutations.item

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.item.ItemInfusedBrew
import net.msrandom.witchery.item.WitcheryItemBook
import net.msrandom.witchery.item.brews.ItemDrinkableBrew
import net.msrandom.witchery.util.getValue

object MutationItems : ItemContentRegistrar(WitcheryMutations.MOD_ID) {
    @JvmStatic
    val mutatingSprig by register("mutating_sprig") {
        ItemMutatingSprig(
            Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1).durability(15)
        )
    }

    @JvmStatic
    val parasyticLouse by register("parasytic_louse") { ItemParasyticLouse(Item.Properties().stacksTo(1)) }

    @JvmStatic
    val concentratedBatBall by register("concentrated_bat_ball") { ItemBatBall(Item.Properties()) }

    @JvmStatic
    val batsBrew by register("brew_of_bats") { ItemBatsBrew(Item.Properties()) }

    @JvmStatic
    val hitchcockBrew by register("brew_of_bodega") { ItemBodegaBrew(Item.Properties()) }

    @JvmStatic
    val infectionBrew by register("brew_of_infection") { ItemInfectionBrew(Item.Properties()) }

    @JvmStatic
    val owletsWing by register("owlets_wing") { Item(Item.Properties()) }

    @JvmStatic
    val eyeOfNewt by register("eye_of_newt") { Item(Item.Properties()) }

    @JvmStatic
    val infusionBrewBase by register("infused_brew_base") {
        ItemDrinkableBrew(
            Item.Properties().rarity(Rarity.RARE),
            MobEffectInstance(MobEffects.WITHER, 200, 3),
        )
    }

    @JvmStatic
    val soaringBrew by register("infused_brew_of_soaring") {
        ItemInfusedBrew(
            Item.Properties().rarity(Rarity.RARE),
            WitcheryMutations.SOARING
        )
    }

    @JvmStatic
    val cursedLeapingBrew by register("brew_of_cursed_leaping") {
        ItemCursedLeapingBrew(Item.Properties())
    }

    @JvmStatic
    val wingedMonkeyFez by registeringItem(::WingedMonkeyFezItem)

    @JvmStatic
    val mutationsBook by register("mutations_book") {
        WitcheryItemBook(Item.Properties())
    }
}
