package net.msrandom.witchery.brewing.potions;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.msrandom.events.priority.CancellableEventArgs;
import net.msrandom.events.priority.PriorityEventHandler;
import net.msrandom.witchery.WitcheryResurrected;
import net.msrandom.witchery.potion.WitcheryPotion;

public class PotionIllFitting extends WitcheryPotion {
    public static final EquipmentSlot[] SLOTS = EquipmentSlot.values();

    public PotionIllFitting(int color) {
        super(MobEffectCategory.HARMFUL, color);
        this.setPermanent();
        this.setIncurable();
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        if (duration % 15 != 0) {
            return false;
        }

        return switch (amplifier) {
            case 3 -> duration <= 60;
            case 2 -> duration <= 45;
            case 1 -> duration <= 30;
            default -> duration <= 15;
        };
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        Level world = entity.level();

        CancellableEventArgs args = new CancellableEventArgs();
        if (world.isClientSide) {
            return true;
        }

        WitcheryResurrected.REMOVE_ARMOR_EVENT.accept(entity, args);
        if (args.isCanceled()) {
            return true;
        }

        EquipmentSlot slot = SLOTS[world.random.nextInt(4) + 2];
        ItemStack armorPiece = entity.getItemBySlot(slot);

        if (!armorPiece.isEmpty()) {
            entity.setItemSlot(slot, ItemStack.EMPTY);
            entity.spawnAtLocation(armorPiece, 0.0f).setPickUpDelay(5 + 5 * amplifier);
        }

        return true;
    }
}
