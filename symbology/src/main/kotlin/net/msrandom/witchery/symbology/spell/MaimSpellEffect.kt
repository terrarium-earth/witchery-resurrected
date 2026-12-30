package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.findSourceOwner

// TODO (release) Rename to something starting with C
class MaimSpellEffect : ProjectileSpellEffect(5, true) {
    init {
        color = 0x6600FF
        size = 2f
    }

    override fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect) {
        if (hit !is EntityHitResult) {
            return
        }

        val target = hit.entity
        val caster = spell.owner

        if (target is Player) {
            if (!spell.playerCast || (spell.findSourceOwner() as? Player)?.canHarmPlayer(target) != false) {
                target.hurt(level.damageSources().indirectMagic(spell, caster), spell.effectLevel * 4f)
            }
        } else if (target is Mob) {
            target.hurt(level.damageSources().indirectMagic(spell, caster), 4.0f)
        }
    }
}
