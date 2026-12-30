package net.msrandom.witchery.infusions.creature;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FireballsCreatureAbility extends CreatureAbility {
    private final Serializer serializer;
    private final int count;

    public FireballsCreatureAbility(Serializer serializer, int count) {
        this.serializer = serializer;
        this.count = count;
    }

    @Override
    public Type<?> getType() {
        return serializer;
    }

    @Override
    public void onActivate(Level level, Player player, int elapsedTicks, HitResult hit) {
        level.levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, player.blockPosition(), 0);

        for (int i = 0; i < count; i++) {
            // TODO This needs randomness when shooting multiple fireballs
            double motionX = -Math.sin(Math.toRadians(player.getYRot())) * Math.cos(Math.toRadians(player.getXRot()));
            double motionY = -Math.sin(Math.toRadians(player.getXRot()));
            double motionZ = Math.cos(Math.toRadians(player.getYRot())) * Math.cos(Math.toRadians(player.getXRot()));

            Fireball fireball = serializer.factory.invoke(level, player, new Vec3(motionX, motionY, motionZ));
            Vec3 vec3 = player.getViewVector(1.0f);
            fireball.moveTo(fireball.getX() + vec3.x(), fireball.getY(), fireball.getZ() + vec3.z(), fireball.getYRot(), fireball.getXRot());
            level.addFreshEntity(fireball);
        }
    }

    public static class Serializer implements Type<FireballsCreatureAbility> {
        private final FireballFactory factory;

        protected Serializer(FireballFactory factory) {
            this.factory = factory;
        }

        @Override
        public MapCodec<FireballsCreatureAbility> codec() {
            return ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("count", 1)
                    .xmap((count) -> new FireballsCreatureAbility(this, count), (ability) -> ability.count);
        }
    }

    @FunctionalInterface
    public interface FireballFactory {
        Fireball invoke(Level world, Player player, Vec3 movement);
    }
}
