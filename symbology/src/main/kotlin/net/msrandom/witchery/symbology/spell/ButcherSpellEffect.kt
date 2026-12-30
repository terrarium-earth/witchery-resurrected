package net.msrandom.witchery.symbology.spell

import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.animal.AbstractGolem
import net.minecraft.world.entity.monster.Witch
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult
import net.msrandom.witchery.entity.EntityEnt
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.potion.PotionEnslaved
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.util.findSourceOwner
import net.msrandom.witchery.util.killPlayer

class ButcherSpellEffect : ProjectileSpellEffect(101, true) {
    init {
        color = 0xFF00
        size = 2.0f
    }

    override fun onCollision(level: Level, hit: HitResult, spell: EntitySpellEffect) {
        if (hit !is EntityHitResult) {
            return
        }

        val caster = spell.owner
        val damageSource = if (caster == null) {
            level.damageSources().magic()
        } else {
            level.damageSources().indirectMagic(caster, spell)
        }

        val target = hit.entity

        if (target is Player) {
            if (!spell.playerCast || (spell.findSourceOwner() as? Player)?.canHarmPlayer(target) != false) {
                target.killPlayer(damageSource)
            }
        } else if (target is Mob) {
            // TODO Use tag here
            if ((PotionEnslaved.canCreatureBeEnslaved(target) || target is Witch || target is EntityEnt || target is AbstractGolem) && target.maxHealth <= 200.0f) {
                target.hurt(damageSource, 200.0f)
            } else {
                target.hurt(damageSource, 25.0f)
            }
        }
    }
}
