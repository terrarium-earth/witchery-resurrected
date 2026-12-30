package net.msrandom.witchery.werewolves.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.SkullBlock;
import net.msrandom.witchery.werewolves.block.WolfHeadType;
import net.msrandom.witchery.werewolves.client.WolfHeadModels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SkullBlockRenderer.class)
public class SkullBlockRendererMixin {
    @ModifyArg(
            method = "getRenderType",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderType;entityCutoutNoCullZOffset(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"
            )
    )
    private static ResourceLocation getRenderType(ResourceLocation location, @Local(argsOnly = true) SkullBlock.Type type, @Local(argsOnly = true) ResolvableProfile profile) {
        if (type == WolfHeadType.WOLF) {
            return WolfHeadModels.INSTANCE.getWolfHeadTexture(profile);
        }

        return location;
    }
}
