package net.msrandom.witchery.werewolves.integration

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.damagesource.DamageSource
import net.msrandom.witchery.init.currentForm
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.integration.WitcheryIntegration
import net.msrandom.witchery.tags.contains
import net.msrandom.witchery.werewolves.entity.EntityWolfman
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits

class TransformationWitcheryIntegration : WitcheryIntegration(WitcheryWerewolves.MOD_ID) {
    override fun cancelDamageCap(player: Player, source: DamageSource): Boolean {
        if (!player.hasTrait(WerewolvesPlayerTraits.lycanthropy)) {
            return false
        }

        if (player.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) != true) {
            return false
        }

        return EntityWolfman.isSilverDamage(source) || source.directEntity.let { it is LivingEntity && it in WitcheryWerewolves.TRANSFORMED_LYCANTHROPE }
    }
}
