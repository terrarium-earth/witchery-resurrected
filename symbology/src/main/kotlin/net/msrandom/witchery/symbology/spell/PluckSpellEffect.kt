package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.entity.EntitySpellEffect
import kotlin.math.pow

class PluckSpellEffect : ProjectileSpellEffect() {
    init {
        color = 0x513726
    }

    override fun onCollision(world: Level, hit: HitResult, spell: EntitySpellEffect) {
        val caster = spell.owner ?: return

        for (item in world.getEntitiesOfClass(ItemEntity::class.java, spell.boundingBox.inflate(3.0.pow(spell.effectLevel - 1)))) {
            item.setPos(caster.x, caster.y + 1.0, caster.z)
        }
    }
}
