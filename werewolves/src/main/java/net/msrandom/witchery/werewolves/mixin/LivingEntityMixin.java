package net.msrandom.witchery.werewolves.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.msrandom.witchery.werewolves.PlayerWerewolfInventory;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @SuppressWarnings("ConstantValue")
    @WrapMethod(method = "getArmorAndBodyArmorSlots")
    private Iterable<ItemStack> addBodyArmor(Operation<Iterable<ItemStack>> original) {
        return PlayerWerewolfInventory.INSTANCE.getArmorSlots((LivingEntity) (Object) this, original.call());
    }

    @WrapMethod(method = "getEquipmentSlotForItem")
    private EquipmentSlot checkWolfArmorSlot(ItemStack stack, Operation<EquipmentSlot> original) {
        return PlayerWerewolfInventory.INSTANCE.getEquipmentSlotForItem((LivingEntity) (Object) this, original.call(stack), stack);
    }
}
