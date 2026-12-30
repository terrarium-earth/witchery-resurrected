package net.msrandom.witchery.dreams.item;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;
import net.msrandom.witchery.dreams.block.DreamBlocks;
import net.msrandom.witchery.entity.KettleBrewProjectile;
import net.msrandom.witchery.item.brews.ItemKettleBrew;
import net.msrandom.witchery.util.WaypointKt;
import net.msrandom.witchery.util.WitcheryEntityUtils;
import net.msrandom.witchery.util.WitcheryWorldUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ItemSolidifyBrew extends ItemKettleBrew {
    protected final Block replacementBlock;

    public ItemSolidifyBrew(Properties properties, Block block) {
        super(properties, true);
        this.replacementBlock = block;
    }

    @Override
    public boolean impact(@NotNull Level level, @NotNull KettleBrewProjectile projectile, @NotNull HitResult hit) {
        if (hit.getType() == HitResult.Type.ENTITY) {
            return spawnAtLocation(level, hit);
        }

        BlockHitResult blockHitResult = hit instanceof BlockHitResult block ? block : null;

        var blockHitPos = blockHitResult != null ? blockHitResult.getBlockPos() : ((EntityHitResult) hit).getEntity().blockPosition().below();
        var pos = blockHitResult != null ? blockHitResult.getBlockPos() : ((EntityHitResult) hit).getEntity().blockPosition();

        BlockState blockHit = level.getBlockState(blockHitPos);
        if (blockHit.getBlock() != DreamBlocks.getHollowTears()) {
            pos = pos.relative(blockHitResult != null ? blockHitResult.getDirection() : Direction.DOWN);
            blockHit = level.getBlockState(pos);
            if (blockHit.getBlock() != DreamBlocks.getHollowTears()) {
                return spawnAtLocation(level, hit);
            }
        }

        spread(level, pos, pos, WitcheryEntityUtils.findSourceOwner(projectile), projectile.getPlayerInitiated());
        return true;
    }

    @Override
    public boolean triggerTrap(@NotNull Level level, @NotNull BlockPos pos, @NotNull Entity entity, @Nullable UUID ownerId, @NotNull ItemStack stack) {
        return spread(level, pos, pos, ownerId == null ? null : WaypointKt.findEntity(level, ownerId), true);
    }

    private boolean checkAndSpread(Level world, BlockPos position, BlockPos original, @Nullable Entity actor, boolean playerThrown) {
        if (!world.getBlockState(position).is(DreamBlocks.getHollowTears())) {
            return false;
        }

        if (!WitcheryWorldUtils.checkPermissions(world, actor, position, playerThrown)) {
            return false;
        }

        WitcheryWorldUtils.addNewParticles(world, ParticleTypes.INSTANT_EFFECT, position.getX() + 0.5, position.getY() + 1.5, position.getZ() + 0.5, 0, 40, 2.0f, 2.0f);
        if (replacementBlock == null) {
            world.removeBlock(position, false);
            if (WitcheryWorldUtils.checkPermissions(world, actor, position.below(), playerThrown) && WitcheryWorldUtils.allowedToSet(world, actor, playerThrown, position.below())) {
                world.removeBlock(position.below(), false);
            }
        } else {
            world.setBlock(position, replacementBlock.defaultBlockState(), Block.UPDATE_ALL);
        }

        spread(world, position, original, actor, playerThrown);
        return true;
    }

    private boolean spread(Level level, BlockPos position, BlockPos original, @Nullable Entity actor, boolean playerThrown) {
        if (Math.abs(original.getX() - position.getX()) >= 64 || Math.abs(original.getY() - position.getY()) >= 64 || Math.abs(original.getZ() - position.getZ()) >= 64) {
            return false;
        }

        boolean changed = false;

        for (Direction direction : Direction.values()) {
            changed |= checkAndSpread(level, position.relative(direction), original, actor, playerThrown);
        }

        return changed;
    }
}
