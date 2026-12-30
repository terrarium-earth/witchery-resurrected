package net.msrandom.witchery.infusions.creature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.msrandom.witchery.util.WitcheryWorldUtils;

public class ExplosionCreatureAbility extends CreatureAbility {
    // TODO Is this right?
    public static final Level.ExplosionInteraction EXPLOSION_INTERACTION = Level.ExplosionInteraction.TNT;

    private final int powerUp;
    private final float radius;

    public ExplosionCreatureAbility(int powerUp, float radius) {
        this.powerUp = powerUp;
        this.radius = radius;
    }

    @Override
    public Type<?> getType() {
        return InfusionsCreatureAbilitySerializers.INSTANCE.getExplosion();
    }

    @Override
    public int extraActivationCost(Level level, Player player, int elapsedTicks, HitResult hit) {
        return elapsedTicks >= powerUp ? 1 : 0;
    }

    @Override
    public void onActivate(Level level, Player player, int elapsedTicks, HitResult hit) {
        if (!level.isClientSide && WitcheryWorldUtils.checkPermissions(level, player, player.blockPosition(), true)) {
            double x = player.getX();
            double y = player.getY();
            double z = player.getZ();
            level.explode(player, x, y, z, radius * (elapsedTicks >= powerUp ? 2 : 1), EXPLOSION_INTERACTION);
        }
    }

    public static class Serializer implements Type<ExplosionCreatureAbility> {
        @Override
        public MapCodec<ExplosionCreatureAbility> codec() {
            return RecordCodecBuilder.mapCodec((instance) -> instance.group(
                    ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("power_up", 60).forGetter((it) -> it.powerUp),
                    ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("radius", 3f).forGetter((it) -> it.radius)
            ).apply(instance, ExplosionCreatureAbility::new));
        }
    }
}
