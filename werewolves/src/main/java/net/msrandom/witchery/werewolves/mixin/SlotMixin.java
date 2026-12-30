package net.msrandom.witchery.werewolves.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.msrandom.witchery.werewolves.PlayerWerewolfInventory;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Slot.class)
public class SlotMixin {
    @WrapMethod(method = "mayPlace")
    private boolean mayPlace(ItemStack stack, Operation<Boolean> original) {
        return original.call(stack) && PlayerWerewolfInventory.INSTANCE.mayPlace((Slot) (Object) this);
    }
}
