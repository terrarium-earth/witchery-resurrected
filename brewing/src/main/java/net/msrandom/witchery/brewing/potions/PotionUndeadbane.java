package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion;
import net.msrandom.witchery.potion.WitcheryPotion;
import net.msrandom.witchery.tags.CreatureTraits;
import net.msrandom.witchery.tags.WitcheryCreatureTraits;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PotionUndeadbane extends WitcheryPotion implements WitcheryBrewPotion {
    public PotionUndeadbane() {
        super(MobEffectCategory.HARMFUL, 0);
    }

    @Override
    public @NotNull MobEffect getEffect() {
        return this;
    }

    @Override
    public boolean isFilterable() {
        return false;
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity thrower, LivingEntity targetEntity, int amplifier, double effectScale) {
        if (targetEntity instanceof Player player && player.getAbilities().instabuild) {
            return;
        }

        if (CreatureTraits.hasCreatureTrait(targetEntity, WitcheryCreatureTraits.UNDEAD)) {
            targetEntity.hurt(targetEntity.damageSources().indirectMagic(source, thrower), (float) Mth.ceil((10 << amplifier) * effectScale));
        } else {
            targetEntity.hurt(targetEntity.damageSources().indirectMagic(source, thrower), (float) Mth.ceil((3 << amplifier) * effectScale));
        }
    }

    @Override
    public boolean isInstantenous() {
        return true;
    }
}
