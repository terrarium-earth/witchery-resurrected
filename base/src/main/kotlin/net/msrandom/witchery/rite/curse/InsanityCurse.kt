package net.msrandom.witchery.rite.curse

import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.util.summonEntity

class InsanityCurse : Curse() {
    override fun affectEntity(level: Int, entity: LivingEntity) {
        val world = entity.level()

        if (world.isClientSide || world.gameTime % 20L != 0L) {
            return
        }

        if (world.random.nextInt(35 - (level.coerceAtMost(3) - 1) * 5) == 0) {
            val creatureType = when (world.random.nextInt(3)) {
                1 -> WitcheryEntities.illusionSpider
                2 -> WitcheryEntities.illusionZombie
                else -> WitcheryEntities.illusionCreeper
            }

            world.summonEntity(creatureType, MobSpawnType.TRIGGERED, entity.blockPosition(), 4, 9) { victimId = entity.uuid }
        } else if (level >= 4 && world.random.nextInt(20) == 0) {
            val sound = if (world.random.nextInt(3) == 1) SoundEvents.ENDERMAN_AMBIENT else SoundEvents.GENERIC_EXPLODE.value()
            world.playSound(null, entity.blockPosition(), sound, SoundSource.HOSTILE, 1f, 1f)
        }
    }
}
