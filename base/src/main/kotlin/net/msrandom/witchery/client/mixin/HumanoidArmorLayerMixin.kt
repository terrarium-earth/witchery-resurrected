package net.msrandom.witchery.client.mixin

import com.llamalad7.mixinextras.sugar.Local
import net.minecraft.client.model.Model
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.client.ArmorModelRenderType
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Redirect

@Mixin(HumanoidArmorLayer::class)
class HumanoidArmorLayerMixin {
    @Redirect(
        at = At(
            "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderType;armorCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;",
        ),
        method = ["renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/Model;ILnet/minecraft/resources/ResourceLocation;)V"],
    )
    fun getRenderType(texture: ResourceLocation, @Local(argsOnly = true) model: Model): RenderType {
        if (model is ArmorModelRenderType) {
            return model.renderType(texture)
        }

        return RenderType.armorCutoutNoCull(texture)
    }
}
