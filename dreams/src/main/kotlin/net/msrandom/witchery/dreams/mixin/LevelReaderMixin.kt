package net.msrandom.witchery.dreams.mixin

import net.msrandom.witchery.dreams.WitcheryDreams
import com.llamalad7.mixinextras.sugar.Local
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.msrandom.witchery.dreams.localizedNightmareSkyDarken
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.ModifyArg

@Mixin(LevelReader::class)
interface LevelReaderMixin {
    @ModifyArg(
        method = ["getMaxLocalRawBrightness(Lnet/minecraft/core/BlockPos;)I"],
        at = At("INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getMaxLocalRawBrightness(Lnet/minecraft/core/BlockPos;I)I"),
    )
    fun getMaxLocalRawBrightness(skyDarken: Int, @Local(argsOnly = true) pos: BlockPos): Int {
        if (this is Level && dimension() == WitcheryDreams.SPIRIT_WORLD) {
            return localizedNightmareSkyDarken(pos)
        }

        return skyDarken
    }
}
