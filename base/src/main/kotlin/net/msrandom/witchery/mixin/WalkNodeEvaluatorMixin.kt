package net.msrandom.witchery.mixin

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.level.pathfinder.NodeEvaluator
import net.minecraft.world.level.pathfinder.PathType
import net.minecraft.world.level.pathfinder.PathfindingContext
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator
import net.msrandom.witchery.entity.ai.HawthornDoorSuperstition
import org.spongepowered.asm.mixin.Mixin

@Mixin(WalkNodeEvaluator::class)
abstract class WalkNodeEvaluatorMixin : NodeEvaluator() {
    @WrapMethod(method = ["getPathType"])
    fun wrapGetPathType(context: PathfindingContext, x: Int, y: Int, z: Int, operation: Operation<PathType?>): PathType? {
        if (HawthornDoorSuperstition.isAvoidingPos(this.mob, x, y, z)) {
            return PathType.DOOR_IRON_CLOSED
        }

        return operation.call(context, x, y, z)
    }
}
