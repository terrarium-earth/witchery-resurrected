package net.msrandom.kotlinutils.features.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.WorldDataConfiguration;
import net.msrandom.kotlinutils.features.ConfigurableFeatureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    /*@WrapOperation(method = "configurePackRepository", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/WorldDataConfiguration;enabledFeatures()Lnet/minecraft/world/flag/FeatureFlagSet;"))
    private static FeatureFlagSet disableFlags(WorldDataConfiguration instance, Operation<FeatureFlagSet> original) {
        return ConfigurableFeatureManager.INSTANCE.excludeDisabled(original.call(instance));
    }

    @WrapOperation(method = "configurePackRepository", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/WorldDataConfiguration;enabledFeatures()Lnet/minecraft/world/flag/FeatureFlagSet;", ordinal = 1))
    private static FeatureFlagSet overrideAllowedFlags(WorldDataConfiguration instance, Operation<FeatureFlagSet> original) {
        return ConfigurableFeatureManager.INSTANCE.includeEnabled(original.call(instance));
    }*/
}
