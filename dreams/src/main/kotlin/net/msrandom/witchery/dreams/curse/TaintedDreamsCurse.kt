package net.msrandom.witchery.dreams.curse

import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.rite.curse.Curse

class TaintedDreamsCurse : Curse() {
    override fun affectEntity(level: Int, entity: LivingEntity) = Unit
}
