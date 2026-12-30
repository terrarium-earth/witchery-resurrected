package net.msrandom.witchery.util

import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.item.*
import net.msrandom.witchery.WitcheryResurrected

object MetalHandler {
    val ORE_BASED_ITEM: TagKey<Item> = TagKey.create(Registries.ITEM, WitcheryResurrected.identifier("ore_based"))
    val ORE_BASED_ARMOR_MATERIAL: TagKey<ArmorMaterial> = TagKey.create(Registries.ARMOR_MATERIAL, WitcheryResurrected.identifier("ore_based"))

    val ORE_BASED_GEMS = tag("gems/ore_based")
    val ORE_BASED_TOOL = tag("tools/ore_based")
    val ORE_BASED_ARMOR = tag("armors/ore_based")

    private fun tag(name: String): TagKey<Item> = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", name))

    // TODO Update for copper tools
    fun isOreBasedTool(item: Item) =
        item is TieredItem && (item.tier == Tiers.IRON || item.tier == Tiers.GOLD || item.tier == Tiers.DIAMOND || item.tier == Tiers.NETHERITE)

    fun isOreBasedArmor(item: Item) =
        item is ArmorItem && item.material.`is`(ORE_BASED_ARMOR_MATERIAL)

    @JvmStatic
    fun isOreBasedGear(stack: ItemStack): Boolean {
        if (stack.isEmpty) {
            return false
        }

        if (stack.`is`(ORE_BASED_ITEM)) {
            return true
        }

        if (isOreBasedTool(stack.item) || isOreBasedArmor(stack.item)) {
            return true
        }

        if (stack.item is TieredItem) {
            return (stack.item as TieredItem).tier.repairIngredient.items.any(::isOreBasedGear)
        }

        if (stack.item is ArmorItem) {
            return (stack.item as ArmorItem).material.value().repairIngredient.get().items.any(::isOreBasedGear)
        }

        return false
    }
}
