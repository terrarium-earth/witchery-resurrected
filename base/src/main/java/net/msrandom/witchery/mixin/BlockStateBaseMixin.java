package net.msrandom.witchery.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.msrandom.witchery.block.BlockPlacedEvent;
import net.msrandom.witchery.block.BlockRemovedEvent;
import net.msrandom.witchery.block.BlockWickerBundle;
import net.msrandom.witchery.block.TrappedPlants;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BlockBehaviour.BlockStateBase.class})
public abstract class BlockStateBaseMixin {
   @Shadow
   @NotNull
   protected abstract BlockState asState();

   @Inject(
      method = "entityInside",
      at = @At("TAIL")
   )
   private void entityInside(Level level, BlockPos pos, Entity entity, CallbackInfo callbackInfo) {
      TrappedPlants.INSTANCE.entityInside(asState(), level, pos, entity);
   }

   @Inject(
      method = "onRemove",
      at = @At("TAIL")
   )
   private void onRemove(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState newState, boolean movedByPiston, @NotNull CallbackInfo callbackInfo) {
      if (!level.isClientSide) {
         var state = asState();
         TrappedPlants.INSTANCE.onRemove(level, pos, state);
         NeoForge.EVENT_BUS.post(new BlockRemovedEvent(level, pos, state));
      }
   }

   @Inject(
        method = "onPlace",
        at = @At("TAIL")
   )
   private void onPlace(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState oldState, boolean movedByPiston, @NotNull CallbackInfo callbackInfo) {
      BlockState state = asState();
      BlockWickerBundle.Companion.handleBlockPlaced(state, level, pos, oldState);
      NeoForge.EVENT_BUS.post(new BlockPlacedEvent(state, level, pos, oldState));
   }
}
