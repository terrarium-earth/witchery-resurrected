package net.msrandom.witchery.init.items

import net.minecraft.core.registries.Registries
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.item.ItemEarmuffs
import net.msrandom.witchery.item.ItemWitchesClothes
import net.msrandom.witchery.util.makeColorMap

object WitcheryEquipmentItems : ItemContentRegistrar(WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val WITCH_HAT by register("witches_hat") {
        ItemWitchesClothes(ArmorItem.Type.HELMET, Item.Properties().rarity(Rarity.UNCOMMON), 2)
    }

    @JvmStatic
    val WITCH_ROBES by register("witches_robes") {
        ItemWitchesClothes(ArmorItem.Type.CHESTPLATE, Item.Properties().rarity(Rarity.UNCOMMON), 2)
    }

    @JvmStatic
    val icySlippers by register("icy_slippers") {
        ItemWitchesClothes(ArmorItem.Type.BOOTS, Item.Properties().rarity(Rarity.UNCOMMON), 1)
    }

    @JvmField
    val EARMUFFS = makeColorMap {
        register("${it.serializedName}_${ItemEarmuffs.EARMUFFS_NAME}") {
            ItemEarmuffs(ArmorItem.Type.HELMET, it, Item.Properties().rarity(Rarity.COMMON))
        }
    }
}
