package net.msrandom.witchery.item.brews

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.potion.PotionGrotesque

class ItemGrotesqueBrew(properties: Properties) : ItemGlassBrew(properties) {
    override fun onDrunk(stack: ItemStack, world: Level, entity: LivingEntity) {
        super.onDrunk(stack, world, entity)
        if (entity is Player) {
            entity.addEffect(MobEffectInstance(WitcheryMobEffects.GROTESQUE, 1200, PotionGrotesque.SPECIAL_AMPLIFIER))
        }
    }
}
