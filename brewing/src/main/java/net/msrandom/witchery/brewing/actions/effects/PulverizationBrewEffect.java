package net.msrandom.witchery.brewing.actions.effects;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.msrandom.witchery.brewing.WitcheryBrewing;
import net.msrandom.witchery.util.CircleUtils;
import net.msrandom.witchery.util.WitcheryBlockUtils;
import net.msrandom.witchery.util.WitcheryWorldUtils;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PulverizationBrewEffect extends BrewEffect {
    public static final DataMapType<Block, Either<Block, FinalPulverisedForm>> PULVERISED_FORM_DATA_MAP = DataMapType.builder(
        WitcheryBrewing.identifier("pulverized_form"),
        Registries.BLOCK,
        Codec.either(BuiltInRegistries.BLOCK.byNameCodec(), FinalPulverisedForm.CODEC)
    ).build();

    public PulverizationBrewEffect() {
        super(0);
    }

    @Override
    public void affectBlock(@Nullable Entity thrower, boolean playerThrown, @Nullable Entity permissionEntity, @NotNull Level world, @NotNull BlockPos position, @NotNull Direction side, int radius, int amplifier, int duration, @NotNull ItemStack stack) {
        if (world.isClientSide) {
            return;
        }

        CircleUtils.filledSphere(Math.max(radius - 1, 1), 1, (x, y, z) -> {
            var pos = position.offset(x, y, z);
            BlockState state = world.getBlockState(pos);
            var pulverisedForm = state.getBlockHolder().getData(PULVERISED_FORM_DATA_MAP);

            if (pulverisedForm == null || !WitcheryWorldUtils.isBlockBreakable(world, permissionEntity, playerThrown, pos, state) || !WitcheryWorldUtils.allowedToSet(world, permissionEntity, playerThrown, pos, state)) {
                return;
            }

            pulverisedForm.ifLeft((pulverised) -> world.setBlock(pos, WitcheryBlockUtils.copyStateProperties(state, pulverised.defaultBlockState()), Block.UPDATE_ALL));

            pulverisedForm.ifRight((finalForm) -> {
                if (finalForm.dropResources) {
                    Block.dropResources(state, world, pos, world.getBlockEntity(pos), thrower, ItemStack.EMPTY);
                    world.addFreshEntity(new ItemEntity(
                            world,
                            pos.getX(),
                            pos.getY(),
                            pos.getZ(),
                            new ItemStack(Blocks.SAND)
                    ));
                }

                world.removeBlock(pos, false);
            });

            WitcheryWorldUtils.addNewParticles(world, ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0.0, 20, 0.25f, 0.25f);
        });

        world.playSound(null, position, SoundEvents.GHAST_SHOOT, SoundSource.NEUTRAL, 0.5f, 2.0f);
    }

    public record FinalPulverisedForm(boolean dropResources) {
        public static final Codec<FinalPulverisedForm> CODEC = Codec.BOOL.fieldOf("drop_resources").xmap(FinalPulverisedForm::new, FinalPulverisedForm::dropResources).codec();
    }
}
