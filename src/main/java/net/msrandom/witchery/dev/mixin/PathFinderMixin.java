package net.msrandom.witchery.dev.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.*;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Mixin(PathFinder.class)
public class PathFinderMixin {

    @Shadow
    @Final
    private BinaryHeap openSet;

    @Inject(method = "findPath(Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/world/level/pathfinder/Node;Ljava/util/Map;FIF)Lnet/minecraft/world/level/pathfinder/Path;", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableSet;of()Lcom/google/common/collect/ImmutableSet;"))
    private void createSet(CallbackInfoReturnable<Path> cir, @Share("closedSet") LocalRef<Set<Node>> closedSet) {
        closedSet.set(new HashSet<>());
    }

    @Inject(method = "findPath(Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/world/level/pathfinder/Node;Ljava/util/Map;FIF)Lnet/minecraft/world/level/pathfinder/Path;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/Node;distanceTo(Lnet/minecraft/world/level/pathfinder/Node;)F"))
    private void addToSet(CallbackInfoReturnable<Path> cir, @Share("closedSet") LocalRef<Set<Node>> closedSet, @Local(ordinal = 1) Node node) {
        closedSet.get().add(node);
    }

    @Inject(method = "findPath(Lnet/minecraft/util/profiling/ProfilerFiller;Lnet/minecraft/world/level/pathfinder/Node;Ljava/util/Map;FIF)Lnet/minecraft/world/level/pathfinder/Path;", at = @At(value = "RETURN"))
    private void setDebug(CallbackInfoReturnable<Path> cir, @Share("closedSet") LocalRef<Set<Node>> closedSet, @Local(argsOnly = true) Map<Target, BlockPos> targetPos) {
        if (cir.getReturnValue() != null) {
            PathInvoker path = (PathInvoker) cir.getReturnValue();
            path.callSetDebug(this.openSet.getHeap(), closedSet.get().toArray(new Node[0]), targetPos.keySet());
        }
    }
}
