package net.msrandom.witchery.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.entity.Visibility;
import net.msrandom.witchery.entity.visibility.EntityAlwaysVisibleManager;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PersistentEntitySectionManager.class)
public final class PersistentEntitySectionManagerMixin {
    @WrapOperation(
         method = {"addEntityWithoutEvent"},
         at = @At(
              value = "INVOKE",
              target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;getEffectiveStatus(Lnet/minecraft/world/level/entity/EntityAccess;Lnet/minecraft/world/level/entity/Visibility;)Lnet/minecraft/world/level/entity/Visibility;"
         )
    )
    public @NotNull Visibility getEffectiveStatusOnRemoval(@NotNull EntityAccess entity, @NotNull Visibility visibility, @NotNull Operation<Visibility> operation) {
        Visibility original =  operation.call(entity, visibility);
        return EntityAlwaysVisibleManager.INSTANCE.wrapEffectiveStatus(entity, original);
    }

    @WrapOperation(
         method = {"lambda$updateChunkStatus$3", "lambda$updateChunkStatus$4"},
         at = @At(
              value = "INVOKE",
              target = "Lnet/minecraft/world/level/entity/EntityAccess;isAlwaysTicking()Z"
         )
    )
    private static boolean wrapIsAlwaysTicking(@NotNull EntityAccess instance, @NotNull Operation<Boolean> operation) {
        return operation.call(instance) || (instance instanceof Entity entity &&  EntityAlwaysVisibleManager.INSTANCE.isAlwaysVisible(entity));
    }
}
