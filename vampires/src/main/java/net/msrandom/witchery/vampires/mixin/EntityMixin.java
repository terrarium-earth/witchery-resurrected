package net.msrandom.witchery.vampires.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.msrandom.witchery.vampires.StealthVampire;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Entity.class)
public class EntityMixin {
    @SuppressWarnings("ConstantValue")
    @WrapMethod(method = "isIgnoringBlockTriggers")
    private boolean isIgnoringBlockTriggers(Operation<Boolean> original) {
        return original.call() || StealthVampire.INSTANCE.isStealthVampire((Entity) (Object) this);
    }
}
