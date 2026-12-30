package net.msrandom.witchery.mixin

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink
import net.minecraft.world.level.pathfinder.Path
import net.msrandom.witchery.entity.ai.HawthornDoorSuperstition
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.Shadow
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(MoveToTargetSink::class)
class MoveToTargetSinkMixin {
    @Shadow
    private var path: Path? = null

    @Inject(at = [At("HEAD")], method = ["start"])
    fun start(level: ServerLevel, entity: Mob, gameTime: Long, callbackInfo: CallbackInfo) {
        HawthornDoorSuperstition.onSetNavigationPath(level, entity, path)
    }
}
