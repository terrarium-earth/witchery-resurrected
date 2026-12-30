package net.msrandom.witchery.werewolves.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Unit;
import net.msrandom.witchery.werewolves.PlayerWerewolfInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(
        method = "handlePlayerCommand",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/HasCustomInventoryScreen;openCustomInventoryScreen(Lnet/minecraft/world/entity/player/Player;)V"
        )
    )
    private void openCustomInventoryScreen(
        ServerboundPlayerCommandPacket packet,
        CallbackInfo ci,
        @Share("customInventoryVehicle") LocalRef<Unit> customInventoryVehicle
    ) {
        customInventoryVehicle.set(Unit.INSTANCE);
    }

    @Inject(method = "handlePlayerCommand", at = @At(value = "TAIL"))
    private void openWolfInventory(
        ServerboundPlayerCommandPacket packet,
        CallbackInfo ci,
        @Share("customInventoryVehicle") LocalRef<Boolean> customInventoryVehicle
    ) {
        if (packet.getAction() == ServerboundPlayerCommandPacket.Action.OPEN_INVENTORY && customInventoryVehicle.get() == null) {
            PlayerWerewolfInventory.INSTANCE.openWolfInventory(player);
        }
    }
}
