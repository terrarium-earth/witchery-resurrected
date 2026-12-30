package net.msrandom.witchery.rite.curse

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.biome.Biome

class OverheatingCurse : Curse() {
    override fun affectEntity(level: Int, entity: LivingEntity) {
        val world = entity.level()

        if (world.isClientSide || entity.level().gameTime % 20L != 0L) {
            return
        }

        if (!entity.isOnFire && world.random.nextInt(30 - (level.coerceAtMost(3) - 1) * 5) == 0) {
            val pos = entity.blockPosition()
            val biome = world.getBiome(pos)
            if (biome.value().getTemperature(pos) >= 1.5 && (!biome.value().hasPrecipitation() || !world.isRaining) && !entity.isInWater) {
                entity.igniteForSeconds(world.random.nextInt((level - 1).coerceIn(2, 4)) + 1f)
            }
        }
    }
}
