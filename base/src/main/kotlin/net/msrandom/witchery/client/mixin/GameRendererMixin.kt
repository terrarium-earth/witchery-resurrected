package net.msrandom.witchery.client.mixin

import net.minecraft.client.DeltaTracker
import net.minecraft.client.renderer.GameRenderer
import net.msrandom.witchery.client.WitcheryResurrectedClient
import net.msrandom.witchery.client.WitcheryResurrectedClient.quit
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(GameRenderer::class)
class GameRendererMixin {
    @Inject(at = [At("HEAD")], method = ["close()V"])
    private fun close(callbackInfo: CallbackInfo?) {
        quit()
    }

    @Inject(at = [At("HEAD")], method = ["resize"])
    private fun resize(width: Int, height: Int, callbackInfo: CallbackInfo) {
        WitcheryResurrectedClient.resize(width, height)
    }

    @Inject(at = [At("TAIL")], method = ["renderLevel"])
    private fun afterLevelRender(deltaTracker: DeltaTracker, callbackInfo: CallbackInfo) {
        WitcheryResurrectedClient.renderPostEffects(deltaTracker.getGameTimeDeltaPartialTick(false))
    }
}
