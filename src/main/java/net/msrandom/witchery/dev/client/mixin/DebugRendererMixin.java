package net.msrandom.witchery.dev.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.debug.PathfindingRenderer;
import net.msrandom.witchery.dev.client.WitcheryDevConstants;
import net.msrandom.witchery.mutations.entity.WingedMonkey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin {

    @Shadow
    @Final
    public PathfindingRenderer pathfindingRenderer;

    @Inject(method = "render", at = @At("TAIL"))
    private void renderPathfinding(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, double camX, double camY, double camZ, CallbackInfo ci) {
        if (!WitcheryDevConstants.DEBUG_RENDERER) return;

        this.pathfindingRenderer.render(poseStack, bufferSource, camX, camY, camZ);

        var level = Minecraft.getInstance().level;
        if (level != null) {
            level.entitiesForRendering().forEach(entity -> {
                if (entity instanceof WingedMonkey monkey) {
                    DebugRenderer.renderFilledBox(
                            poseStack,
                            bufferSource,
                            monkey.getPathfindingBoundingBox().move(-camX, -camY, -camZ),
                            1f, 1f, 0f, 0.5f
                    );
                }
            });
        }
    }
}
