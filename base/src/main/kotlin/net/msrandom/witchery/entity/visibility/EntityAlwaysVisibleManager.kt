package net.msrandom.witchery.entity.visibility

import net.minecraft.world.entity.Entity
import net.minecraft.world.level.entity.EntityAccess
import net.minecraft.world.level.entity.Visibility
import java.util.function.Predicate

object EntityAlwaysVisibleManager {
    private val predicates = mutableListOf<Predicate<Entity>>()

    @JvmStatic
    fun addPredicate(predicate: Predicate<Entity>) {
        predicates.add(predicate)
    }

    fun isAlwaysVisible(entity: Entity) = predicates.any {
        it.test(entity)
    }

    @JvmStatic
    fun updateVisibility(entity: Entity) {
        val callback = entity.levelCallback

        if (callback is SectionManagerCallbackExtension) {
            callback.updateVisibility()
        }
    }

    fun wrapEffectiveStatus(entityAccess: EntityAccess, original: Visibility): Visibility {
        if (original.isAccessible || entityAccess !is Entity || !isAlwaysVisible(entityAccess)) {
            return original
        }

        return Visibility.TRACKED
    }

    interface SectionManagerCallbackExtension {
        fun updateVisibility()
    }
}
