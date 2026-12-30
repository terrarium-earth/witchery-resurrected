package net.msrandom.witchery.init.items

import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.item.ItemDemonicBlood
import net.msrandom.witchery.item.ItemPurifiedMilk

object WitcheryFumeItems : ItemContentRegistrar(WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val FOUL_FUME by registerItem("foul_fume")

    @JvmStatic
    val DIAMOND_VAPOR by registerItem("diamond_vapor")

    @JvmStatic
    val VITRIOL_OIL by registerItem("oil_of_vitriol")

    @JvmStatic
    val HORNED_ONE_EXHALE by registerItem("exhale_of_the_horned_one")

    @JvmStatic
    val GODDESS_BREATH by registerItem("breath_of_the_goddess")

    @JvmStatic
    val GODDESS_TEAR by registerItem("tear_of_the_goddess")

    @JvmStatic
    val REBIRTH_HINT by registerItem("hint_of_rebirth")

    @JvmStatic
    val MAGIC_WHIFF by registerItem("whiff_of_magic")

    @JvmStatic
    val MISFORTUNE_REEK by registerItem("reek_of_misfortune")

    @JvmStatic
    val PURITY_ODOR by registerItem("odor_of_purity")

    @JvmStatic
    val LUCK_DROP by registerItem("drop_of_luck")

    @JvmStatic
    val ENDER_DEW by registerItem("ender_dew")

    @JvmStatic
    val DEMONIC_BLOOD by registerItem("demonic_blood", ::ItemDemonicBlood)

    @JvmStatic
    val PURIFIED_MILK by register("purified_milk") { ItemPurifiedMilk(Item.Properties().rarity(Rarity.UNCOMMON)) }
}
