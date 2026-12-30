package net.msrandom.witchery.brewing.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance;
import net.msrandom.witchery.util.WitcheryEntityUtils;

import java.util.ArrayList;
import java.util.List;

// TODO Handle
public class EntityLiquidBrewDroplet extends ThrowableProjectile {
    private final List<ItemBrewEffectInstance> effects = new ArrayList<>();
    private int color;

    public EntityLiquidBrewDroplet(EntityType<EntityLiquidBrewDroplet> type, Level world) {
        super(type, world);
    }

    public EntityLiquidBrewDroplet(Level world) {
        this(BrewingEntities.getDroplet(), world);
    }

    public EntityLiquidBrewDroplet(Level world, double x, double y, double z, List<ItemBrewEffectInstance> effects, int color) {
        this(world);
        this.setPos(x, y, z);
        this.effects.addAll(effects);
        this.color = color;
    }

    protected void onHit(HitResult hit) {
        if (this.level().isClientSide) {
            discard();
            return;
        }

        this.level().levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, blockPosition(), color);
        switch (hit.getType()) {
            case BLOCK: {
                var blockHit = (BlockHitResult) hit;
                effects.forEach((effect) -> effect.blockRitualSideEffect(null, WitcheryEntityUtils.findSourceOwner(this), level(), blockHit.getBlockPos(), blockHit.getDirection(), 1, 1.0));
                break;
            }
            case ENTITY: {
                var entityHit = (EntityHitResult) hit;
                if (entityHit.getEntity() instanceof LivingEntity entity) {
                    effects.forEach((effect) -> effect.entityRitualSideEffect(null, entity, 1));
                }
                break;
            }
        }

        this.discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        if (!effects.isEmpty()) {
            RegistryOps<Tag> ops = registryAccess().createSerializationContext(NbtOps.INSTANCE);

            var effectsTag = new ListTag();

            for (var effect : effects) {
                effectsTag.add(ItemBrewEffectInstance.CODEC.encodeStart(ops, effect).getOrThrow());
            }

            tag.put("Effects", effectsTag);
        }
        tag.putInt("Color", color);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        effects.clear();
        if (tag.contains("Effects")) {
            RegistryOps<Tag> ops = registryAccess().createSerializationContext(NbtOps.INSTANCE);
            for (Tag effectTag : tag.getList("Effects", Tag.TAG_COMPOUND)) {
                effects.add(ItemBrewEffectInstance.CODEC.parse(ops, effectTag).getOrThrow());
            }
        }

        if (this.effects.isEmpty()) {
            this.discard();
            return;
        }

        color = tag.getInt("Color");
    }
}
