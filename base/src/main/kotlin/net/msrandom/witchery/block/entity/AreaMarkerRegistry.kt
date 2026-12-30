package net.msrandom.witchery.block.entity

import net.minecraft.core.Holder
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.village.poi.PoiManager
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.init.WitcheryPointsOfInterest
import net.msrandom.witchery.init.WitcheryTileEntities
import java.util.function.Predicate
import kotlin.streams.asSequence

// TODO Make this configurable somehow? it feels like it should be configurable on the block or rite level
//  The former is easy enough as a config, the latter is more complicated
const val MAX_AREA_PROTECTION_RANGE = 32

// TODO use for more things than just teleport & direct curses
object AreaMarkerRegistry {
    val allProtectionMarkers = Predicate<Holder<PoiType>> {
        it in WitcheryPointsOfInterest.areaProtectionPointsOfInterest
    }

    fun getProtectionEntities(predicate: Predicate<Holder<PoiType>>, entity: LivingEntity) =
        (entity.level() as ServerLevel).poiManager.findAll(
            predicate,
            { true },
            entity.blockPosition(),
            MAX_AREA_PROTECTION_RANGE,
            PoiManager.Occupancy.ANY,
        ).asSequence().mapNotNull {
            WitcheryTileEntities.AREA_RITE_PROTECTION.getBlockEntity(entity.level(), it)
        }

    fun isProtectionActive(entity: LivingEntity, poi: Holder<PoiType>): Boolean {
        for (blockEntity in getProtectionEntities(poi::equals, entity)) {
            if (entity !is Player || !blockEntity.isKiller(entity)) {
                return true
            }
        }

        return false
    }
}
