package net.msrandom.witchery.infusions.creature;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.msrandom.witchery.infusions.infusion.OtherwhereInfusion;
import net.msrandom.witchery.init.WitcherySounds;
import net.msrandom.witchery.util.WitcheryWorldUtils;

public class TeleportCreatureAbility extends CreatureAbility {
    @Override
    public Type<?> getType() {
        return InfusionsCreatureAbilitySerializers.INSTANCE.getTeleport();
    }

    @Override
    public void onActivate(Level level, Player player, int elapsedTicks, HitResult hit) {
        if (hit == null) {
            level.playSound(
                null,
                player.blockPosition(),
                WitcherySounds.GENERIC_FAILURE.value(),
                SoundSource.BLOCKS,
                0.5f,
                WitcheryWorldUtils.getRandomPitch(level)
            );
            return;
        }

        level.playSound(
            null,
            player.blockPosition(),
            SoundEvents.ENDERMAN_TELEPORT,
            player.getSoundSource(),
            0.5f,
            WitcheryWorldUtils.getRandomPitch(level)
        );

        WitcheryWorldUtils.addNewParticles(
            level,
            ParticleTypes.PORTAL,
            player.getX(),
            player.getY(),
            player.getZ(),
            0.0,
            20,
            0.5,
            2.0
        );

        OtherwhereInfusion.teleportEntity(player, hit);

        level.playSound(
            null,
            player.blockPosition(),
            SoundEvents.ENDERMAN_TELEPORT,
            player.getSoundSource(),
            0.5f,
            WitcheryWorldUtils.getRandomPitch(level)
        );

        WitcheryWorldUtils.addNewParticles(
            level,
            ParticleTypes.PORTAL,
            player.getX(),
            player.getY(),
            player.getZ(),
            0.0,
            20,
            0.5,
            2.0
        );
    }
}
