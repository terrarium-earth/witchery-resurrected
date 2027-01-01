package net.msrandom.witchery.item

import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.ArmorMaterial
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.WitcheryArmorMaterials
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.toolTipKey

open class ItemWitchesClothes(material: Holder<ArmorMaterial>, armorSlot: Type, properties: Properties) : ArmorItem(material, armorSlot, properties) {
    constructor(armorSlot: Type, properties: Properties) : this(WitcheryArmorMaterials.WITCHES_CLOTHES, armorSlot, properties)

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        tooltipComponents.add("$descriptionId.info1".asTranslated)
        tooltipComponents.add("$descriptionId.info2".asTranslated)
    }

    override fun getArmorTexture(
        stack: ItemStack,
        entity: Entity,
        slot: EquipmentSlot,
        layer: ArmorMaterial.Layer,
        innerModel: Boolean,
    ): ResourceLocation = layer.texture(false)
}
