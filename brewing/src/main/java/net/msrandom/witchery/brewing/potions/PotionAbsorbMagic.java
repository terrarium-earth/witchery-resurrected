package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.msrandom.witchery.potion.WitcheryPotion;

public class PotionAbsorbMagic extends WitcheryPotion {
    public PotionAbsorbMagic(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }

    /* TODO (infusions)
    @Override
    public void onLivingHurt(Level world, LivingEntity entity, LivingHurtEvent event, int amplifier) {
        if (!world.isClientSide && event.getSource().is(Tags.DamageTypes.IS_MAGIC)()) {
            float damageAbsorbed = event.getAmount() * 0.2f * (amplifier + 1);
            event.setAmount(event.getAmount() - damageAbsorbed);
            if (entity instanceof Player) {
                Player player = (Player) entity;
                int maxEnergy = Infusion.getMaxEnergy(player);
                if (maxEnergy > 0 && damageAbsorbed > 1.0f) {
                    int energy = Infusion.getCurrentEnergy(player);
                    Infusion.setCurrentEnergy(player, Math.min(energy + (int) damageAbsorbed, maxEnergy));
                }
            }
        }
    }*/
}
