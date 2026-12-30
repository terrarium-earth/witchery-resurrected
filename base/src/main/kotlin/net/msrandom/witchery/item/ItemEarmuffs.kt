package net.msrandom.witchery.item

import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.*
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.asTipKey
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeColorMap
import net.msrandom.witchery.util.makeDescriptionId

class ItemEarmuffs(armorSlot: Type, private val color: DyeColor, properties: Properties) : ArmorItem(ArmorMaterials.LEATHER, armorSlot, properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        if (!stack.isEmpty) {
            tooltipComponents.add(TOOLTIP_KEY.asTranslated)
        }
    }

    override fun getArmorTexture(
        stack: ItemStack,
        entity: Entity,
        slot: EquipmentSlot,
        layer: ArmorMaterial.Layer,
        innerModel: Boolean
    ) = ARMOR_TEXTURES[color]

    companion object {
        const val EARMUFFS_NAME = "earmuffs"
        val TOOLTIP_KEY: String = makeDescriptionId("item", WitcheryResurrected.identifier(EARMUFFS_NAME)).asTipKey

        private val ARMOR_TEXTURES = makeColorMap {
            WitcheryResurrected.identifier("textures/models/armor/${it.serializedName}_$EARMUFFS_NAME.png")
        }

        @JvmStatic
        fun isHelmWorn(entity: Player): Boolean {
            val currentArmor = entity.getItemBySlot(EquipmentSlot.HEAD)
            // TODO Use tag
            return currentArmor.item is ItemEarmuffs
        }
    }
}
