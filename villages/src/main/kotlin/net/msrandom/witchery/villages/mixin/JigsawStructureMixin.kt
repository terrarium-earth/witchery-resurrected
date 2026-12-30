package net.msrandom.witchery.villages.mixin

import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure
import net.msrandom.witchery.villages.JigsawStructureModifier
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At

@Mixin(JigsawStructure::class)
class JigsawStructureMixin {
    @WrapOperation(
        at = [At("FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JigsawStructure;maxDepth:I")],
        method = ["findGenerationPoint"],
    )
    fun wrapMaxDepth(instance: JigsawStructure, original: Operation<Int>) =
        original.call(instance) +
                (JigsawStructureModifier.modifier(instance)?.extraDepth ?: 0)

    @WrapOperation(
        at = [At("FIELD", target = "Lnet/minecraft/world/level/levelgen/structure/structures/JigsawStructure;maxDistanceFromCenter:I")],
        method = ["findGenerationPoint"],
    )
    fun wrapMaxDistanceFromCenter(instance: JigsawStructure, original: Operation<Int>) =
        original.call(instance) +
                (JigsawStructureModifier.modifier(instance)?.extraDistanceFromCenter ?: 0)
}
