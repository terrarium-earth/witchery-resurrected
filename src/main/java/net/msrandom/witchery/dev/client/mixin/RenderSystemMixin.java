package net.msrandom.witchery.dev.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.msrandom.witchery.dev.client.WitcheryDevConstants;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderSystem.class)
public class RenderSystemMixin {
    @WrapMethod(method = "initRenderer")
    private static void initRenderer(int level, boolean sync, Operation<Void> original) {
        original.call(level, WitcheryDevConstants.SYNC_OPENGL);
    }
}
