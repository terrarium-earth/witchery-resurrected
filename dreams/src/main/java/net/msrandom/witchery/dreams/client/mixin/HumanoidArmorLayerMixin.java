package net.msrandom.witchery.dreams.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.msrandom.witchery.dreams.WitcheryDreams;
import net.msrandom.witchery.dreams.item.BarkBelt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HumanoidArmorLayer.class)
public class HumanoidArmorLayerMixin {

    @WrapOperation(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"))
    public Item renderArmorPiece(ItemStack instance, Operation<Item> original, @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) EquipmentSlot slot) {
        var value = entity.getItemBySlot(EquipmentSlot.LEGS).get(WitcheryDreams.getBarkCharges());
        if (value == null) return original.call(instance);

        int charges = Math.min(value, BarkBelt.getMaxChargeLevel(entity));

        boolean shouldHide = switch (slot) {
            case HEAD -> charges >= 7;
            case CHEST -> charges >= 1;
            case LEGS, FEET -> charges >= 4;
            default -> false;
        };

        return shouldHide ? Items.AIR : original.call(instance);
    }

}
