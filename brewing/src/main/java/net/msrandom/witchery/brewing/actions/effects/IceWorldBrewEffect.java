package net.msrandom.witchery.brewing.actions.effects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.msrandom.witchery.brewing.WitcheryBrewing;
import net.msrandom.witchery.util.CircleUtils;
import net.msrandom.witchery.util.WitcheryBlockUtils;
import net.msrandom.witchery.util.WitcheryWorldUtils;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class IceWorldBrewEffect extends BrewEffect {
    // TODO stockades
    public static final DataMapType<Block, Block> ICE_FORM_DATA_MAP = DataMapType.builder(
        WitcheryBrewing.identifier("ice_form"),
        Registries.BLOCK,
        BuiltInRegistries.BLOCK.byNameCodec()
    ).build();

    public IceWorldBrewEffect() {
        super(0);
    }

    @Override
    public void affectBlock(@Nullable Entity thrower, boolean playerThrown, @Nullable Entity permissionEntity, @NotNull Level world, @NotNull BlockPos position, @NotNull Direction side, int radius, int amplifier, int duration, @NotNull ItemStack stack) {
        if (world.isClientSide) {
            return;
        }

        int sphereRadius = (int) Math.ceil(Math.max(radius * 1.5, 1.0));

        CircleUtils.filledSphere(sphereRadius, 1, (x, y, z) -> {
            var pos = position.offset(x, y, z);
            BlockState state = world.getBlockState(pos);

            if (!WitcheryWorldUtils.isBlockBreakable(world, permissionEntity, playerThrown, pos, state) || !WitcheryWorldUtils.allowedToSet(world, permissionEntity, playerThrown, pos)) {
                return;
            }

            var iceForm = state.getBlockHolder().getData(ICE_FORM_DATA_MAP);

            if (iceForm == null) {
                return;
            }

            world.removeBlock(pos, false);

            var iceState = WitcheryBlockUtils.copyStateProperties(state, iceForm.defaultBlockState());
            world.setBlock(pos, iceState, Block.UPDATE_ALL);
            iceForm.setPlacedBy(world, pos, iceState, thrower instanceof LivingEntity living ? living : null, new ItemStack(iceForm));

            WitcheryWorldUtils.addNewParticles(
                    world,
                    ParticleTypes.SMOKE,
                    pos.getX() + 0.5,
                    pos.getY() + 1,
                    pos.getZ() + 0.5,
                    0.0,
                    20,
                    0.25f,
                    0.25f
            );
        });

        world.playSound(null, position, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.5f, 2.0f);
    }
}
