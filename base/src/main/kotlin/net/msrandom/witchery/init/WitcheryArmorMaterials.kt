package net.msrandom.witchery.init

import net.minecraft.core.registries.Registries
import net.minecraft.world.item.ArmorMaterial
import net.minecraft.world.item.ArmorMaterials
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected

object WitcheryArmorMaterials : ContentRegistrar<ArmorMaterial>(Registries.ARMOR_MATERIAL, WitcheryResurrected.MOD_ID) {
    @JvmField
    val WITCHES_CLOTHES = register("witch_clothes") {
        val leather = ArmorMaterials.LEATHER.value()

        ArmorMaterial(
            leather.defense(),
            leather.enchantmentValue(),
            leather.equipSound(),
            leather.repairIngredient(), // TODO Impregnated leather?
            listOf(ArmorMaterial.Layer(WitcheryResurrected.identifier("witches_clothes"), "", true)),
            leather.toughness(),
            leather.knockbackResistance(),
        )
    }
}
