package net.msrandom.witchery.werewolves.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.msrandom.witchery.werewolves.PlayerWerewolfInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    @WrapMethod(method = "canUseSlot")
    private boolean canUseSlot(EquipmentSlot slot, Operation<Boolean> original) {
        return PlayerWerewolfInventory.INSTANCE.canUseSlot((Player) (Object) this, slot, original.call(slot));
    }

    @WrapMethod(method = "getItemBySlot")
    private ItemStack getItemBySlot(EquipmentSlot slot, Operation<ItemStack> original) {
        ItemStack stack = original.call(slot);

        if (!stack.isEmpty()) {
            return stack;
        }

        return PlayerWerewolfInventory.INSTANCE.getItemBySlot((Player) (Object) this, slot);
    }

    @Inject(method = "setItemSlot", at = @At("TAIL"))
    private void setItemSlot(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
        PlayerWerewolfInventory.INSTANCE.setItemSlot((Player) (Object) this, slot, stack);
    }

    @Inject(method = "dropEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;dropAll()V"))
    private void drop(CallbackInfo ci) {
        PlayerWerewolfInventory.INSTANCE.drop((Player) (Object) this);
    }
}
