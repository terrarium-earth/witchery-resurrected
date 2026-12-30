package net.msrandom.witchery.vampires.item

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.*
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.translationComponent
import net.msrandom.witchery.vampires.client.model.FeminineVampireArmor
import net.msrandom.witchery.vampires.client.model.MasculineVampireArmor

class ItemVampireClothes(material: Holder<ArmorMaterial>, private val kind: ArmorSetKind, armorType: Type) :
    ArmorItem(material, armorType, Properties().durability(armorType.getDurability(15)).rarity(Rarity.UNCOMMON)) {
    override fun getArmorTexture(
        stack: ItemStack,
        entity: Entity,
        slot: EquipmentSlot,
        layer: ArmorMaterial.Layer,
        innerModel: Boolean,
    ): ResourceLocation = when (kind) {
        ArmorSetKind.MASCULINE -> MasculineVampireArmor.SET.getTexture(layer, innerModel, entity)
        ArmorSetKind.FEMININE -> FeminineVampireArmor.SET.getTexture(layer, innerModel, entity)
        else -> layer.texture(innerModel)
    }

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        tooltipComponents.add(translationComponent("$descriptionId.tip"))
    }

    companion object {
        private fun clothesWorn(entity: LivingEntity): Int {
            var pieces = 0
            for (i in 2..5) {
                val item = entity.getItemBySlot(EquipmentSlot.values()[i])
                if (item.item is ItemVampireClothes && (item.item as ItemVampireClothes).kind != ArmorSetKind.METALLIC) {
                    ++pieces
                }
            }
            return pieces
        }

        fun isDrinkBoostActive(entity: LivingEntity) = clothesWorn(entity) >= 2
        fun isFlameProtectionActive(entity: LivingEntity) = clothesWorn(entity) >= 3
        fun isMesmeriseBoostActive(entity: LivingEntity) = clothesWorn(entity) >= 3
        fun isExtendedFlameProtectionActive(entity: LivingEntity) = clothesWorn(entity) >= 4
    }

    enum class ArmorSetKind {
        MASCULINE,
        FEMININE,
        METALLIC,
    }
}
