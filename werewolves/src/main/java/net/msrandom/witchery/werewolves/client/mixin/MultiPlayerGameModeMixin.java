package net.msrandom.witchery.werewolves.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.msrandom.witchery.werewolves.PlayerWerewolfInventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapMethod(method = "isServerControlledInventory")
    private boolean isServerControlledInventory(Operation<Boolean> original) {
        return original.call() || PlayerWerewolfInventory.INSTANCE.isWolfForm(minecraft.player);
    }
}
