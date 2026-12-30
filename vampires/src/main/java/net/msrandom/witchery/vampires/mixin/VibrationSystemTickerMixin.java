package net.msrandom.witchery.vampires.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.msrandom.witchery.vampires.StealthVampire;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(VibrationSystem.Ticker.class)
public interface VibrationSystemTickerMixin {
    @WrapOperation(method = "receiveVibration", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gameevent/vibrations/VibrationSystem$User;onReceiveVibration(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;F)V"))
    private static void receiveVibration(VibrationSystem.User instance, ServerLevel level, BlockPos pos, Holder<GameEvent> gameEventHolder, Entity entity, Entity projectileOwner, float distance, Operation<Void> original) {
        var stealthVampire = StealthVampire.INSTANCE.isStealthVampire(entity);

        if (stealthVampire) {
            if (!gameEventHolder.is(StealthVampire.INDIRECT_VIBRATION)) {
                return;
            }
        }

        var stealthVampireProjectileOwner = StealthVampire.INSTANCE.isStealthVampire(projectileOwner);
        if (stealthVampireProjectileOwner) {
            if (!gameEventHolder.is(StealthVampire.INDIRECT_VIBRATION)) {
                return;
            }
        }

        var filteredEntity = stealthVampire ? null : entity;
        var filteredProjectileOwner = stealthVampireProjectileOwner ? null : projectileOwner;

        original.call(
            instance,
            level,
            pos,
            gameEventHolder,
            filteredEntity,
            filteredProjectileOwner,
            distance
        );
    }
}
