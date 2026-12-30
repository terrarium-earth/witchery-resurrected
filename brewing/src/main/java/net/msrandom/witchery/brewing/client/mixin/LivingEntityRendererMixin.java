package net.msrandom.witchery.brewing.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import net.msrandom.witchery.brewing.potions.PotionTinting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin<T extends LivingEntity> {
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
        var tinting = entity.getActiveEffects().stream().filter(it -> it.getEffect().value() instanceof PotionTinting).findAny().orElse(null);

        if (tinting != null) {
            int tint = ((PotionTinting) tinting.getEffect().value()).getDyeColor().getTextureDiffuseColor();
            int newColor = FastColor.ARGB32.multiply(color, FastColor.ARGB32.color(0xFF, tint));

            original.call(instance, poseStack, vertexConsumer, packedLight, packedOverlay, newColor);

            return;
        }

        original.call(instance, poseStack, vertexConsumer, packedLight, packedOverlay, color);
    }
}
