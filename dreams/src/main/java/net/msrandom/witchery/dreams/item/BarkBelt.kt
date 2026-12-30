package net.msrandom.witchery.dreams.item

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item

object BarkBelt {
    val BARK_BELT_CHARGE_INCREASE: TagKey<Item> = TagKey.create(Registries.ITEM, WitcheryDreams.identifier("bark_belt_charge_increase"))
    val BARK_BELT: TagKey<Item> = TagKey.create(Registries.ITEM, WitcheryDreams.identifier("bark_belt"))

    private const val CHARGE_PER_PIECE = 2

    @JvmStatic
    fun getMaxChargeLevel(entity: LivingEntity): Int {
        var level = 0

        for (slot in EquipmentSlot.entries) {
            if (!slot.isArmor) {
                // Check armor in general rather than just humanoid armor, to allow compatibility with other non-human forms and other mods
                continue
            }

            val stack = entity.getItemBySlot(slot)
            if (stack.`is`(BARK_BELT_CHARGE_INCREASE)) {
                level += CHARGE_PER_PIECE
            }
        }

        return level
    }
}
