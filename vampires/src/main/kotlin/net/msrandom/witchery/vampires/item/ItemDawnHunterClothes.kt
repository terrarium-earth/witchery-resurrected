package net.msrandom.witchery.vampires.item

/*
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.level.Level
import net.neoforged.common.ISpecialArmor.ArmorProperties
import net.msrandom.witchery.hunters.item.ItemHunterClothes
import net.msrandom.witchery.util.extension
import net.msrandom.witchery.vampires.traits.TransformationPlayerTraits
import net.msrandom.witchery.vampires.traits.VampirismPlayerTrait.Companion.isVampire

class ItemDawnHunterClothes(slot: EquipmentSlot) : ItemHunterClothes(slot) {
    override fun onArmorTick(world: Level, player: Player, stack: ItemStack?) {
        if (!world.isClientSide && player.tickCount % 20 == 2) {
            if (player.hasTrait(TransformationPlayerTraits.vampirism)) {
                player.hurt(level.damageSources().in_fire(), 1.0f)
            }
        }
    }

    override fun getProperties(player: LivingEntity?, armor: ItemStack, source: DamageSource, damage: Double, slot: Int): ArmorProperties? {
        return if (source.trueSource.isVampire()) {
            ArmorProperties(0, damageReduceAmount * 2.5 / 25.0, armor.maxDamage + 1 - armor.damageValue)
        } else {
            super.getProperties(player, armor, source, damage, slot)
        }
    }

    override fun damageArmor(entity: LivingEntity, stack: ItemStack, source: DamageSource, damage: Int, slot: Int) {
        if (source.trueSource.isVampire()) {
            return
        }
        super.damageArmor(entity, stack, source, damage, slot)
    }
}
*/
