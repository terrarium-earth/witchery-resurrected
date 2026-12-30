package net.msrandom.witchery.mixin

import com.google.common.collect.ImmutableList
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
import com.mojang.datafixers.util.Pair
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.BehaviorControl
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.schedule.Activity
import net.msrandom.witchery.entity.ai.HawthornDoorSuperstition
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At

@Mixin(Villager::class)
class VillagerMixin {
    @WrapOperation(
        method = ["registerBrainGoals"],
        at = [
            At(
                "INVOKE",
                target = "Lnet/minecraft/world/entity/ai/Brain;addActivity(Lnet/minecraft/world/entity/schedule/Activity;Lcom/google/common/collect/ImmutableList;)V",
            ),
        ],
    )
    private fun `witchery$addHawthornDoorSuperstitionGoals`(
        brain: Brain<Villager>,
        activity: Activity,
        behaviors: ImmutableList<Pair<Int, BehaviorControl<Villager>>>,
        operation: Operation<Void>,
    ) {
        if (activity == Activity.CORE) {
            operation.call(
                brain,
                activity,
                ImmutableList.builder<Pair<Int, BehaviorControl<Villager>>>()
                    .addAll(behaviors)
                    .add(Pair.of(0, HawthornDoorSuperstition.avoidHawthornDoors()))
                    .build(),
            )
        } else {
            operation.call(brain, activity, behaviors)
        }
    }
}
