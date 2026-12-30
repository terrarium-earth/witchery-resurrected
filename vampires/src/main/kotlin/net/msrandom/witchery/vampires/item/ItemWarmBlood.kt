package net.msrandom.witchery.vampires.item

import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.item.ItemSimpleEdible
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.drinkHumanBlood

class ItemWarmBlood(properties: Properties) : ItemSimpleEdible(properties) {
    override fun use(world: Level, entity: LivingEntity) {
        if (!world.isClientSide && entity is Player) {
            if (entity.hasTrait(VampiresPlayerTraits.vampirism)) {
                entity.drinkHumanBlood(500)
            } else {
                entity.addEffect(MobEffectInstance(MobEffects.HUNGER, 120))
            }
        }
    }
}
