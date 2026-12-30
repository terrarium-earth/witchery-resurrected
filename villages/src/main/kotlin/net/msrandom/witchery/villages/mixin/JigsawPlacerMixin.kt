/*
package net.msrandom.witchery.villages.mixin

import com.llamalad7.mixinextras.expression.Definition
import com.llamalad7.mixinextras.expression.Expression
import com.llamalad7.mixinextras.injector.ModifyExpressionValue
import com.llamalad7.mixinextras.sugar.Local
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At

@Mixin(targets = [$$"net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer"])
class JigsawPlacerMixin {
    @ModifyExpressionValue(
        method = ["tryPlacingChildren"],
        at = [At("MIXINEXTRAS:EXPRESSION")]
    )
    @Definition(id = "maxDepth", field = [$$"Lnet/minecraft/world/level/levelgen/structure/pools/JigsawPlacement$Placer;maxDepth:I"])
    @Expression("? + 1 <= this.maxDepth")
    fun bypassGenerationDepthLimit(value: Boolean, @Local(name = [$$"$$37"], ordinal = 1) jigsaw: StructureTemplate.StructureBlockInfo): Boolean {
        return value || (jigsaw.nbt()?.getBoolean("bypass_jigsaw_depth") == true)
    }
}
*/
