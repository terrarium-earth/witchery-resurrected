package net.msrandom.witchery.covens.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.msrandom.witchery.covens.entity.EntityCovenWitch;
import net.msrandom.witchery.init.WitcheryBlocks;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin extends NodeEvaluator {
    @WrapMethod(method = "getPathType")
    private PathType wrapGetPathType(PathfindingContext context, int x, int y, int z, Operation<PathType> operation) {
        PathType original = operation.call(context, x, y, z);

        if (original != PathType.DOOR_WOOD_CLOSED) {
            return original;
        }

        if (!(mob instanceof EntityCovenWitch)) {
            return original;
        }

        boolean isHawthornDoor = mob.level().getBlockState(new BlockPos(x, y, z)).is(WitcheryBlocks.getHawthornDoor());

        // Coven witches _never_ open hawthorn doors, even if they can walk through them and open other wooden doors
        return isHawthornDoor ? PathType.DOOR_IRON_CLOSED : original;
    }
}
