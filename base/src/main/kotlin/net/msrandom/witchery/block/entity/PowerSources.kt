package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.ai.village.poi.PoiManager
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.msrandom.witchery.init.WitcheryPointsOfInterest
import net.msrandom.witchery.init.WitcheryTileEntities
import kotlin.jvm.optionals.getOrNull

// TODO Make this possibly infinite
//  As it stands, the altar and void bramble use POIs which allow finding blocks with high performance at a certain range
//  But the altar has configurable range, meaning it can go infinitely high, so POIs no longer work
//  One possible solution world SavedData with a binary tree representing power source locations, this way searching from any point in the world is (decently) fast
//  But for now, we accept the limitation of a maximum range
const val MAX_POWER_RANGE = 36

object PowerSources {
    fun isAreaNullified(level: Level, pos: BlockPos) = (level as ServerLevel).poiManager.find(
        { it == WitcheryPointsOfInterest.powerNullifier },
        { true },
        pos,
        MAX_AREA_PROTECTION_RANGE,
        PoiManager.Occupancy.ANY,
    ).isPresent

    fun findClosestPowerSource(level: Level, pos: BlockPos): PowerSource? {
        val powerSourcePos = (level as ServerLevel).poiManager.findClosest(
            { it == WitcheryPointsOfInterest.powerSource },
            {
                val altar = level.getCapability(PowerSource.CAPABILITY, it) ?: return@findClosest false

                // TODO Get altar block closest to the current position to make the "core" of the altar irrelevant to the distance
                pos.distSqr(it) < altar.range * altar.range
            },
            pos,
            MAX_POWER_RANGE,
            PoiManager.Occupancy.ANY,
        ).getOrNull() ?: return null

        return level.getCapability(PowerSource.CAPABILITY, powerSourcePos)
    }

    fun findClosestPowerSource(entity: BlockEntity) = findClosestPowerSource(entity.level!!, entity.blockPos)
}
