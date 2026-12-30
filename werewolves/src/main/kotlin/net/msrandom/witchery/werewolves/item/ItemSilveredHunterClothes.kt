/*
package net.msrandom.witchery.werewolves.item

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.level.Level
import net.neoforged.common.ISpecialArmor.ArmorProperties
import net.msrandom.witchery.hunters.item.ItemHunterClothes
import net.msrandom.witchery.resources.CreatureTraitManager.creatureTraits
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits
import net.msrandom.witchery.util.extension

class ItemSilveredHunterClothes(slot: EquipmentSlot) : ItemHunterClothes(slot) {
    override fun onArmorTick(world: Level, player: Player, stack: ItemStack?) {
        if (!world.isClientSide && player.tickCount % 20 == 2) {
            val playerEx = player.extension
            if (playerEx.hasPlayerTrait(WerewolvesPlayerTraits.lycanthropy)) {
                player.hurt(level.damageSources().in_fire(), 1.0f)
            }
        }
    }

    override fun getProperties(player: LivingEntity?, armor: ItemStack, source: DamageSource, damage: Double, slot: Int): ArmorProperties? {
        return if (source.trueSource.let { it is LivingEntity && it in WitcheryWerewolves.TRANSFORMED_LYCANTHROPE }) {
            source.trueSource?.hurt(level.damageSources().in_fire(), 1.0f)
            ArmorProperties(0, damageReduceAmount * 2.5 / 25.0, armor.maxDamage + 1 - armor.damageValue)
        } else {
            super.getProperties(player, armor, source, damage, slot)
        }
    }

    override fun damageArmor(entity: LivingEntity, stack: ItemStack, source: DamageSource, damage: Int, slot: Int) {
        if (source.trueSource.let { it is LivingEntity && it in WitcheryWerewolves.TRANSFORMED_LYCANTHROPE }) {
            return
        }
        super.damageArmor(entity, stack, source, damage, slot)
    }

    companion object {
        fun isWolfProtectionActive(entity: LivingEntity): Boolean {
            for (i in 2..5) {
                val item = entity.getItemBySlot(EquipmentSlot.values()[i]).item
                if (item !is ItemSilveredHunterClothes) {
                    return false
                }
            }
            return true
        }
    }
}
*/
