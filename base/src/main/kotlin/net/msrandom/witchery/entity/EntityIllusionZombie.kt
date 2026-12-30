package net.msrandom.witchery.entity

import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader

class EntityIllusionZombie(type: EntityType<out EntityIllusionZombie>, world: Level) : EntityIllusion(type, world, EntityType.ZOMBIE) {
    override val fakeLivingSound: SoundEvent?
        get() = SoundEvents.ZOMBIE_AMBIENT

    // Accurate pathfinding logic to make the illusion more realistic
    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) =
        -level.getPathfindingCostFromLightLevels(pos)
}
