package net.msrandom.witchery.mutations.item

import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.neoforged.bus.api.ICancellableEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent

sealed class ParasyticLouseDamageEvent(
    entity: Player,
    val source: DamageSource,
    val attacker: Entity,
    val wasLouseUsed: Boolean,
) : PlayerEvent(entity) {
    class Pre(entity: Player, source: DamageSource, attacker: Entity, wasLouseUsed: Boolean) : ParasyticLouseDamageEvent(entity, source, attacker, wasLouseUsed), ICancellableEvent
    class Post(entity: Player, source: DamageSource, attacker: Entity, wasLouseUsed: Boolean) : ParasyticLouseDamageEvent(entity, source, attacker, wasLouseUsed)
}
