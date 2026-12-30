package net.msrandom.witchery.dreams.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.msrandom.witchery.dreams.DreamsDataExtensions;
import net.msrandom.witchery.extensions.WitcheryExtendedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin<T extends LivingEntity> {
    @WrapMethod(method = "getRenderType")
    private RenderType getRenderType(T livingEntity, boolean bodyVisible, boolean translucent, boolean glowing, Operation<RenderType> original) {
        if (translucent) {
            return original.call(livingEntity, bodyVisible, true, glowing);
        }

        if (livingEntity instanceof Player player && WitcheryExtendedData.get(DreamsDataExtensions.MANIFESTED_GHOST, player)) {
            return original.call(livingEntity, bodyVisible, true, glowing);
        }

        return original.call(livingEntity, bodyVisible, false, glowing);
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V")
    )
    private void render(
        EntityModel<T> instance,
        PoseStack poseStack,
        VertexConsumer vertexConsumer,
        int packedLight,
        int packedOverlay,
        int color,
        Operation<Void> original,
        @Local(argsOnly = true) T entity
    ) {
        int alpha = FastColor.ARGB32.alpha(color);

        if (alpha > 130 && entity instanceof Player player && WitcheryExtendedData.get(DreamsDataExtensions.MANIFESTED_GHOST, player)) {
            original.call(instance, poseStack, vertexConsumer, packedLight, packedOverlay, FastColor.ARGB32.color(130, color));
            return;
        }

        original.call(instance, poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
