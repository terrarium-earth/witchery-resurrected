package net.msrandom.witchery.brewing.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.msrandom.witchery.util.WitcheryEntityUtils;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static net.msrandom.witchery.util.WitcheryWorldUtils.canReplace;

public class FlamesEffectEntity extends ThrowableProjectile {
    private int amplifier;

    public FlamesEffectEntity(EntityType<FlamesEffectEntity> type, Level world) {
        super(type, world);
    }

    public FlamesEffectEntity(Level world) {
        super(BrewingEntities.getFlames(), world);
    }

    public FlamesEffectEntity(Level world, double x, double y, double z, int amplifier) {
        this(world);
        this.setPos(x, y, z);
        this.amplifier = amplifier;
    }

    public static void flames(Level level, BlockPos pos, int amplifier, @Nullable UUID ownerId) {
        for (int i = 0; i < amplifier + 3; ++i) {
            FlamesEffectEntity flames = new FlamesEffectEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, amplifier);
            double maxSpeed = 0.1;
            double doubleSpeed = 0.2;
            flames.ownerUUID = ownerId;
            flames.lerpMotion(level.random.nextDouble() * doubleSpeed - maxSpeed, level.random.nextDouble() * 0.05 + 0.3, level.random.nextDouble() * doubleSpeed - maxSpeed);
            level.addFreshEntity(flames);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    protected void onHit(HitResult hit) {
        if (this.level().isClientSide || hit.getType() == HitResult.Type.MISS) {
            return;
        }

        switch (hit.getType()) {
            case BLOCK: {
                var blockHitResult = (BlockHitResult) hit;
                BlockPos pos = blockHitResult.getBlockPos().relative(blockHitResult.getDirection());
                if (canReplace(this.level(), pos, WitcheryEntityUtils.findSourceOwner(this), true)) {
                    this.level().setBlock(pos, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
                }
                if (this.amplifier - 1 > 0) {
                    flames(this.level(), pos, this.amplifier - 1, ownerUUID);
                }
                break;
            }
            case ENTITY: {
                if (((EntityHitResult) hit).getEntity() instanceof LivingEntity livingEntity) {
                    livingEntity.igniteForSeconds(5f);
                    break;
                }

                break;
            }
            default: {
                break;
            }
        }

        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Level", this.amplifier);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.amplifier = tag.getInt("Level");
    }
}
