package net.msrandom.witchery.brewing.potions;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.msrandom.witchery.potion.WitcheryPotion;

public class PotionResizing extends WitcheryPotion {
    public PotionResizing(int color) {
        super(color);
    }

    public static float getScaleFactor(int amplifier) {
        return switch (amplifier) {
            case 0 -> 0.25f;
            case 1 -> 0.4f;
            default -> amplifier;
        };
    }

    private static int getDamage(MobEffectInstance instance) {
        if (instance == null) {
            return 3;
        }

        int amplifier = instance.getAmplifier();

        if (amplifier < 2) {
            return amplifier + 1;
        }

        return Math.min(amplifier, 3) + 2;
    }

    public static float getDamageMultiplier(MobEffectInstance amplifierA, MobEffectInstance amplifierB) {
        int sizeA = getDamage(amplifierA);
        int sizeB = getDamage(amplifierB);
        return sizeA / (float) sizeB;
    }
}
