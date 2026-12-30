package net.msrandom.witchery.vampires

import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.gameevent.GameEvent
import net.msrandom.witchery.tags.hasCreatureTrait

object StealthVampire {
    @JvmField
    val INDIRECT_VIBRATION: TagKey<GameEvent> = TagKey.create(Registries.GAME_EVENT, WitcheryVampires.identifier("indirect_vibration"))

    fun isStealthVampire(entity: Entity?): Boolean {
        if (entity == null) {
            return false
        }

        if (entity is LivingEntity && entity.hasEffect(MobEffects.GLOWING)) {
            return false
        }

        if (!entity.hasCreatureTrait(VampireTags.VAMPIRE)) {
            return false
        }

        val pos = entity.blockPosition()
        val level = entity.level()

        val brightness = if (level.isThundering) {
            level.getMaxLocalRawBrightness(pos, 10)
        } else {
            level.getMaxLocalRawBrightness(pos)
        }

        return brightness <= 7
    }
}
