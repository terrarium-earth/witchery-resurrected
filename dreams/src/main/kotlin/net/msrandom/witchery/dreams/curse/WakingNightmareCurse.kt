package net.msrandom.witchery.dreams.curse

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.dreams.DreamsDataExtensions
import net.msrandom.witchery.dreams.entity.DreamEntities
import net.msrandom.witchery.dreams.entity.EntityNightmare
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.rite.curse.Curse
import net.msrandom.witchery.util.summonEntity
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class WakingNightmareCurse : Curse() {
    override fun affectEntity(level: Int, entity: LivingEntity) {
        if (entity is Player && entity.level().dimension() != WitcheryDreams.SPIRIT_WORLD) {
            val world = entity.level()
            var change = 160
            var chance = 340
            repeat(level) {
                chance -= change
                change /= 2
            }
            if (entity.random.nextInt(chance) == 0) {
                val entities = world.getEntitiesOfClass(EntityNightmare::class.java, entity.boundingBox.inflate(16.0, 8.0, 16.0))
                var hasNightmare = false
                for (nightmare in entities) {
                    if (entity.uuid == DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[nightmare].getOrNull()) {
                        hasNightmare = true
                        break
                    }
                }
                if (!hasNightmare) {
                    world.summonEntity(DreamEntities.nightmare, MobSpawnType.TRIGGERED, entity.blockPosition(), 2, 6) {
                        DreamsDataExtensions.NIGHTMARE_TORMENT_VICTIM[this] = Optional.of(entity.getUUID())
                        target = entity
                    }
                }
            }
        }
    }
}
