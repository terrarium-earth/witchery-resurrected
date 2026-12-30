package net.msrandom.witchery.infusions.creature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.msrandom.witchery.util.WitcheryWorldUtils;

public class SoundCreatureAbility extends CreatureAbility {
    private final Holder<SoundEvent> sound;

    public SoundCreatureAbility(Holder<SoundEvent> sound) {
        this.sound = sound;
    }

    public SoundCreatureAbility(SoundEvent sound) {
        this(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound));
    }

    @Override
    public Type<?> getType() {
        return InfusionsCreatureAbilitySerializers.INSTANCE.getSound();
    }

    @Override
    public void onActivate(Level level, Player player, int elapsedTicks, HitResult hit) {
        level.playSound(null, player.blockPosition(), sound.value(), player.getSoundSource(), 0.5f, WitcheryWorldUtils.getRandomPitch(level));
    }

    public static class Serializer implements Type<SoundCreatureAbility> {
        @Override
        public MapCodec<SoundCreatureAbility> codec() {
            return SoundEvent.CODEC.fieldOf("sound").xmap(SoundCreatureAbility::new, (it) -> it.sound);
        }
    }
}
