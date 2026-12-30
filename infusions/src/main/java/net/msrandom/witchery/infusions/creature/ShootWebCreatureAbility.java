package net.msrandom.witchery.infusions.creature;

import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.Level;
import net.msrandom.witchery.infusions.entity.ShotSpiderWeb;
import net.msrandom.witchery.util.WitcheryWorldUtils;

public class ShootWebCreatureAbility extends CreatureAbility {
    @Override
    public Type<?> getType() {
        return InfusionsCreatureAbilitySerializers.INSTANCE.getShootWeb();
    }

    @Override
    public void onActivate(Level level, Player player, int elapsedTicks, HitResult hit) {
        if (!level.isClientSide) {
            level.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, player.getSoundSource(), 0.5f, WitcheryWorldUtils.getRandomPitch(level));
            ShotSpiderWeb web = new ShotSpiderWeb(level, player);
            web.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, 1.5f, 1);
            level.addFreshEntity(web);
        }
    }
}
