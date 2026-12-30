package net.msrandom.witchery.client.mixin

import com.google.gson.JsonObject
import com.llamalad7.mixinextras.sugar.Local
import net.minecraft.client.renderer.block.model.BlockElement
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
import org.spongepowered.asm.mixin.injection.callback.LocalCapture

@Mixin(BlockElement.Deserializer::class)
class BlockElementDeserializerMixin {
    @Inject(at = [At("NEW", target = "com/google/gson/JsonParseException")], method = ["getAngle"], cancellable = true, locals = LocalCapture.CAPTURE_FAILHARD)
    fun getAngle(json: JsonObject, callbackInfoReturnable: CallbackInfoReturnable<Float>, @Local angle: Float) {
        callbackInfoReturnable.returnValue = angle
    }
}
