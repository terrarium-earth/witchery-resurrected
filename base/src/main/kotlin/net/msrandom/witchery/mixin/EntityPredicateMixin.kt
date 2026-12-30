package net.msrandom.witchery.mixin

import com.llamalad7.mixinextras.sugar.Local
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.EntityTypePredicate
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.contains
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.Shadow
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.Redirect
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.streams.asSequence

// Slightly cursed.
//  Basically, when an entity predicate is trying to match an entity, and it's matching the type predicate, we check if the type predicate is checking a tag.
//
//  If it is, then we check if any creature traits "intercept" that tag, and if they are we check them instead.
//  Effectively, this allows defining entity type tags as creature traits (so per individual instead)
@Mixin(EntityPredicate::class)
abstract class EntityPredicateMixin {
    @Redirect(at = At("INVOKE", target = "Lnet/minecraft/advancements/critereon/EntityTypePredicate;matches(Lnet/minecraft/world/entity/EntityType;)Z"), method = ["matches(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;)Z"])
    private fun matches(typePredicate: EntityTypePredicate, entityType: EntityType<*>, @Local(argsOnly = true) entity: Entity): Boolean {
        return typePredicate.matches(entityType) || CreatureTrait.interceptEntityPredicate(entity, typePredicate)
    }
}
