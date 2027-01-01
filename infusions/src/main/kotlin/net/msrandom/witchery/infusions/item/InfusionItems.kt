package net.msrandom.witchery.infusions.item

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.item.ItemWitchesClothes
import net.msrandom.witchery.item.brews.ItemDrinkableBrew
import net.msrandom.witchery.util.getValue

object InfusionItems : ItemContentRegistrar(WitcheryInfusions.MOD_ID) {
    @JvmStatic
    val witchesHand by register("witches_hand") { ItemWitchHand(Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)) }

    @JvmStatic
    val lightGhost by register("ghost_of_the_light") {
        ItemDrinkableBrew(
            Item.Properties(),
            MobEffectInstance(MobEffects.POISON, 1200, 1)
        )
    }

    @JvmStatic
    val worldSoul by register("soul_of_the_world") {
        ItemDrinkableBrew(
            Item.Properties(),
            MobEffectInstance(MobEffects.POISON, 1200, 1)
        )
    }

    @JvmStatic
    val otherwhereSpirit by register("spirit_of_the_otherwhere") {
        ItemDrinkableBrew(
            Item.Properties(),
            MobEffectInstance(MobEffects.POISON, 1200, 1)
        )
    }

    @JvmStatic
    val infernalAnimus by register("infernal_animus") {
        ItemDrinkableBrew(
            Item.Properties(),
            MobEffectInstance(MobEffects.POISON, 1200, 1),
            MobEffectInstance(MobEffects.WITHER, 1200 * 3, 2),
        )
    }

    @JvmStatic
    val rubySlippers by register("ruby_slippers") { ItemWitchesClothes(ArmorItem.Type.BOOTS, Item.Properties(), 1) }

    @JvmStatic
    val seepingShoes by register("seeping_shoes") { ItemWitchesClothes(ArmorItem.Type.BOOTS, Item.Properties(), 1) }
}
