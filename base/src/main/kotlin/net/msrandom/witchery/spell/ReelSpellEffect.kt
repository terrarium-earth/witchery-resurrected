package net.msrandom.witchery.spell

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.util.pushTowards
import kotlin.math.pow

class ReelSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0x513726
    }

    override fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect) {
        val caster = spell.owner ?: return

        for (entity in level.getEntitiesOfClass(
            LivingEntity::class.java,
            spell.boundingBox.inflate(2.0.pow(spell.effectLevel))
        )) {
            entity.pushTowards(caster.position(), 0.04, 0.1)
        }
    }
}
