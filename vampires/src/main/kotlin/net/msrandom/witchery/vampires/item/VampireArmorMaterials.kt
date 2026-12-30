package net.msrandom.witchery.vampires.item

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.ArmorMaterial
import net.minecraft.world.item.ArmorMaterials
import net.minecraft.world.item.crafting.Ingredient
import net.msrandom.kotlinutils.registry.ContentRegistrar

object VampireArmorMaterials : ContentRegistrar<ArmorMaterial>(Registries.ARMOR_MATERIAL, WitcheryVampires.MOD_ID) {
    private val FEMININE_CLOTHES_LAYER = WitcheryVampires.identifier("vampire/feminine")
    private val MASCULINE_CLOTHES_LAYER = WitcheryVampires.identifier("vampire/masculine")
    private val METALLIC_ARMOR_LAYER = WitcheryVampires.identifier("vampire/metallic")

    @JvmField
    val METALLIC_VAMPIRE_ARMOR = register("metallic_vampire_armor") {
        ArmorMaterial(
            ArmorMaterials.IRON.value().defense(),
            ArmorMaterials.GOLD.value().enchantmentValue(),
            ArmorMaterials.CHAIN.value().equipSound(),
            ArmorMaterials.IRON.value().repairIngredient(),
            listOf(
                ArmorMaterial.Layer(METALLIC_ARMOR_LAYER),
                ArmorMaterial.Layer(
                    METALLIC_ARMOR_LAYER,
                    "_tint",
                    true,
                ),
                ArmorMaterial.Layer(
                    METALLIC_ARMOR_LAYER,
                    "_correction",
                    false,
                ),
            ),
            ArmorMaterials.CHAIN.value().toughness(),
            ArmorMaterials.CHAIN.value().knockbackResistance(),
        )
    }

    @JvmField
    val FEMININE_VAMPIRE_CLOTHES = register("feminine_vampire_clothes") {
        ArmorMaterial(
            ArmorMaterials.LEATHER.value().defense(),
            ArmorMaterials.GOLD.value().enchantmentValue(),
            ArmorMaterials.LEATHER.value().equipSound(),
            { Ingredient.of(VampireItems.wovenCruor) },
            listOf(
                ArmorMaterial.Layer(FEMININE_CLOTHES_LAYER),
                ArmorMaterial.Layer(
                    FEMININE_CLOTHES_LAYER,
                    "_tint",
                    true,
                ),
                ArmorMaterial.Layer(
                    FEMININE_CLOTHES_LAYER,
                    "_correction",
                    false,
                ),
            ),
            ArmorMaterials.LEATHER.value().toughness(),
            ArmorMaterials.LEATHER.value().knockbackResistance(),
        )
    }

    @JvmField
    val MASCULINE_VAMPIRE_CLOTHES = register("masculine_vampire_clothes") {
        ArmorMaterial(
            ArmorMaterials.LEATHER.value().defense(),
            ArmorMaterials.GOLD.value().enchantmentValue(),
            ArmorMaterials.LEATHER.value().equipSound(),
            { Ingredient.of(VampireItems.wovenCruor) },
            listOf(
                ArmorMaterial.Layer(MASCULINE_CLOTHES_LAYER),
                ArmorMaterial.Layer(
                    MASCULINE_CLOTHES_LAYER,
                    "_tint",
                    true,
                ),
                ArmorMaterial.Layer(
                    MASCULINE_CLOTHES_LAYER,
                    "_correction",
                    false,
                ),
            ),
            ArmorMaterials.LEATHER.value().toughness(),
            ArmorMaterials.LEATHER.value().knockbackResistance(),
        )
    }

    @JvmField
    val MASCULINE_PANTS_VAMPIRE_CLOTHES = register("masculine_pants_vampire_clothes") {
        ArmorMaterial(
            ArmorMaterials.LEATHER.value().defense(),
            ArmorMaterials.GOLD.value().enchantmentValue(),
            ArmorMaterials.LEATHER.value().equipSound(),
            { Ingredient.of(VampireItems.wovenCruor) },
            listOf(ArmorMaterial.Layer(MASCULINE_CLOTHES_LAYER)),
            ArmorMaterials.LEATHER.value().toughness(),
            ArmorMaterials.LEATHER.value().knockbackResistance(),
        )
    }
}
