package net.msrandom.witchery.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.msrandom.witchery.entity.familiar.Familiars;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Entity.class)
public class EntityMixin {
    @SuppressWarnings("ConstantValue")
    @WrapMethod(method = "fireImmune")
    private boolean isFireImmune(Operation<Boolean> operation) {
        return operation.call() || Familiars.isFamiliarFireImmune((Entity) (Object) this);
    }
}
