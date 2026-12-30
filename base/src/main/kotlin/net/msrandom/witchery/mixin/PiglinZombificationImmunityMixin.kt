package net.msrandom.witchery.mixin

import com.llamalad7.mixinextras.injector.ModifyExpressionValue
import net.minecraft.tags.BiomeTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.monster.hoglin.Hoglin
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At

@Mixin(value = [AbstractPiglin::class, Hoglin::class])
class PiglinZombificationImmunityMixin {
    @ModifyExpressionValue(
        method = ["isConverting"],
        at = [At("INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;piglinSafe()Z")]
    )
    fun isConverting(value: Boolean): Boolean {
        if (value) {
            return true
        }

        val entity = this as Entity

        // Allow piglins and hoglins to exist outside the nether without zombifying so long as they are still in their environment
        //  Used for the spirit world and the Curse of Hell on Earth.
        return entity.level().getBiome(blockPosition()).`is`(BiomeTags.IS_NETHER)
    }
}
