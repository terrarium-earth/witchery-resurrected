package net.msrandom.witchery.mixin

import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.entity.EntityAccess
import net.minecraft.world.level.entity.EntitySection
import net.minecraft.world.level.entity.Visibility
import net.msrandom.witchery.entity.visibility.EntityAlwaysVisibleManager
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.Shadow
import org.spongepowered.asm.mixin.injection.At

@Mixin(targets = [$$"net.minecraft.world.level.entity.PersistentEntitySectionManager$Callback"])
abstract class PersistentEntitySectionManagerCallbackMixin<T : EntityAccess> : EntityAlwaysVisibleManager.SectionManagerCallbackExtension {
    @Shadow
    private var realEntity: Entity? = null

    @Shadow
    private lateinit var currentSection: EntitySection<T>

    @Shadow
    abstract fun updateStatus(oldVisibility: Visibility, newVisibility: Visibility)

    @WrapOperation(
        method = ["onRemoval"],
        at = [At(
            "INVOKE",
            target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;getEffectiveStatus(Lnet/minecraft/world/level/entity/EntityAccess;Lnet/minecraft/world/level/entity/Visibility;)Lnet/minecraft/world/level/entity/Visibility;"
        )],
    )
    fun getEffectiveStatusOnRemoval(entity: T, visibility: Visibility, operation: Operation<Visibility>): Visibility {
        val original = operation.call(entity, visibility)

        return EntityAlwaysVisibleManager.wrapEffectiveStatus(entity, original)
    }

    override fun updateVisibility() {
        val visibility = currentSection.status

        if (visibility.isAccessible) {
            // Already visible, no need to make more visible
            return
        }

        // If we're newly always visible (ie pet who was bound as familiar), then the old status must have been hidden, and vice versa.
        if (realEntity != null && EntityAlwaysVisibleManager.isAlwaysVisible(realEntity!!)) {
            updateStatus(Visibility.HIDDEN, Visibility.TRACKED)
        } else {
            updateStatus(Visibility.TRACKED, Visibility.HIDDEN)
        }
    }
}
