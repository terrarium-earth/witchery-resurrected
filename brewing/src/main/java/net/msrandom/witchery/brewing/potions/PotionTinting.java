package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.DyeColor;
import net.msrandom.witchery.potion.WitcheryPotion;

public class PotionTinting extends WitcheryPotion {
    private final DyeColor color;

    public PotionTinting(DyeColor color) {
        super(MobEffectCategory.NEUTRAL, color.getTextureDiffuseColor());
        this.color = color;
        this.setIncurable();
    }

    public DyeColor getDyeColor() {
        return color;
    }
}
