package net.msrandom.witchery.potion

import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.animal.AbstractGolem
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.util.isNotBoss
import java.util.*
import kotlin.jvm.optionals.getOrNull

class PotionEnslaved(color: Int) : WitcheryPotion(MobEffectCategory.HARMFUL, color) {
    companion object {
        fun setEnslaverForMob(entity: Mob?, player: Player?): Boolean {
            if (entity == null || player == null) {
                return false
            }
            val masterId = WitcheryDataExtensions.masterId[entity].getOrNull()
            if (player.uuid != masterId) {
                WitcheryDataExtensions.masterId[entity] = Optional.of(player.uuid)
                entity.addEffect(MobEffectInstance(WitcheryMobEffects.ENSLAVED, Int.MAX_VALUE))
                entity.target = null
                if (entity is PathfinderMob) {
                    entity.lastHurtByMob = null
                }
                return true
            }
            return false
        }

        @JvmStatic
        fun isMobEnslavedBy(entity: Mob, player: Player): Boolean {
            return player.uuid == WitcheryDataExtensions.masterId[entity].getOrNull()
        }

        fun canCreatureBeEnslaved(entity: LivingEntity) =
            // TODO Can be entirely a tag
            entity is Mob &&
                    entity.isNotBoss &&
                    entity !is AbstractGolem &&
                    !entity.type.`is`(WitcheryTags.CAN_NOT_BE_ENSLAVED)

        fun getMobEnslaverId(entity: Mob) = WitcheryDataExtensions.masterId[entity].getOrNull()
    }
}
