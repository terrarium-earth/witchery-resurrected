package net.msrandom.witchery.brewing.potions

import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.item.brews.ItemLoveBrew.Companion.convertZombie
import net.msrandom.witchery.item.brews.ItemLoveBrew.Companion.fallInLove
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.addNewParticles

class PotionLove(color: Int) : WitcheryPotion(color) {
    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int): Boolean {
        return duration % 20 == 7
    }

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        if (entity.level().isClientSide) {
            return true
        }

        if (entity is Animal) {
            if (entity.isBaby && !entity.isInLove) {
                fallInLove(entity, null)
            }
        } else if (entity is Zombie) {
            if (!entity.isBaby) {
                convertZombie(entity, null)
            }
        } else if (entity is AbstractPiglin && !entity.isBaby) {
            fallInLove(entity)
        } else if (entity is Villager && !entity.isBaby) {
            fallInLove(entity)
        } else if (entity is Player && entity.random.nextBoolean()) {
            entity.level().addNewParticles(
                ParticleTypes.HEART,
                entity.x,
                entity.y + 1.0,
                entity.z,
                0.0,
                20,
                0.6,
                entity.bbHeight + 0.2,
            )
        }

        return true
    }
}
