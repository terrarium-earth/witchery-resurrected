package net.msrandom.witchery.init.items

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.item.ItemQuicklime
import net.msrandom.witchery.item.brews.*
import net.msrandom.witchery.util.getValue

object WitcheryBrewItems : ItemContentRegistrar(WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val REDSTONE_SOUP by
        register("redstone_soup") {
            ItemDrinkableBrew(Item.Properties(), MobEffectInstance(MobEffects.HEALTH_BOOST, 2400, 1))
        }

    @JvmStatic
    val FLYING_OINTMENT by
        register("flying_ointment") {
            ItemDrinkableBrew(Item.Properties().rarity(Rarity.RARE), MobEffectInstance(MobEffects.POISON, 1200, 2))
        }

    @JvmStatic
    val MYSTIC_UNGUENT by
        register("mystic_unguent") {
            ItemDrinkableBrew(Item.Properties().rarity(Rarity.RARE), MobEffectInstance(MobEffects.WEAKNESS, 1200, 1))
        }

    @JvmStatic
    val VINES_BREW by registerItem("brew_of_vines", ::ItemVinesBrew)

    @JvmStatic
    val WEBS_BREW by registerItem("brew_of_webs", ::ItemWebsBrew)

    @JvmStatic
    val THORNS_BREW by registerItem("brew_of_thorns", ::ItemThornsBrew)

    @JvmStatic
    val INK_BREW by registerItem("brew_of_ink", ::ItemInkBrew)

    @JvmStatic
    val SPROUTING_BREW by registerItem("brew_of_sprouting", ::ItemSproutingBrew)

    @JvmStatic
    val EROSION_BREW by registerItem("brew_of_erosion", ::ItemErosionBrew)

    @JvmStatic
    val LOVE_BREW by registerItem("love_brew", ::ItemLoveBrew)

    @JvmStatic
    val FROST_BREW by registerItem("brew_of_frost", ::ItemFrostBrew)

    @JvmStatic
    val SUBSTITUTION_BREW by registerItem("brew_of_substitution", ::ItemSubstitutionBrew)

    @JvmStatic
    val GROTESQUE_BREW by register("brew_of_the_grotesque") { ItemGrotesqueBrew(Item.Properties().rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val DEPTHS_BREW by register("brew_of_the_depths") { ItemDepthsBrew(Item.Properties().rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val frogsTongueBrew by register(
        "brew_of_frogs_tongue"
    ) { ItemFrogsTongueBrew(Item.Properties()) }

    @JvmStatic
    val CONGEALED_SPIRIT by
        register("congealed_spirit") {
            ItemGlassBrew(Item.Properties().rarity(Rarity.UNCOMMON), MobEffectInstance(MobEffects.NIGHT_VISION, 600, 1))
        }

    val mineEffects
        get() = entries.filter {
            it is TrappedPlants.TrappedPlant && it !is ItemQuicklime && it !is ItemFrogsTongueBrew && it !is ItemSubstitutionBrew
        }
}
