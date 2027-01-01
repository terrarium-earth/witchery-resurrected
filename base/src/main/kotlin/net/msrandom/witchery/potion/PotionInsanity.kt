package net.msrandom.witchery.potion

import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.EntityIllusion
import net.msrandom.witchery.init.WitcheryEntities.illusionCreeper
import net.msrandom.witchery.init.WitcheryEntities.illusionSpider
import net.msrandom.witchery.init.WitcheryEntities.illusionZombie
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.summonEntity
import kotlin.math.abs
import kotlin.math.max

class PotionInsanity(color: Int) : WitcheryPotion(MobEffectCategory.HARMFUL, color) {
    init {
        this.setIncurable()
        this.setPermanent()
    }

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int): Boolean {
        return duration % 20 == 13
    }

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        if (entity !is Player) {
            return false
        }

        val world = entity.level()
        val level = max(0, amplifier) + 1
        if (world.random.nextInt(if (level > 2) 25 else (if (level > 1) 30 else 35)) == 0) {
            val creatureType: EntityType<out EntityIllusion> = when (world.random.nextInt(3)) {
                1 -> illusionSpider
                2 -> illusionZombie
                else -> illusionCreeper
            }

            world.summonEntity(creatureType, MobSpawnType.TRIGGERED, entity.blockPosition(), 4, 9) {
                setTarget(entity)
                victimId = entity.getUUID()
            }
        } else if (level >= 4 && world.random.nextInt(20) == 0) {
            val sound = if (world.random.nextInt(3) == 1) {
                SoundEvents.ENDERMAN_AMBIENT
            } else {
                SoundEvents.GENERIC_EXPLODE.value()
            }

            entity.playSoundAt(sound, entity.soundSource, 1f, 1f)
        }

        return true
    }

    companion object {
        const val EFFECT_INTERVAL = 60

        // TODO Make these have different "insane" effects
        @JvmField
        val EFFECTS = listOf(
            WitcheryResurrected.identifier("cheese_flavored"),
            WitcheryResurrected.identifier("finely_groomed"),
            WitcheryResurrected.identifier("waffle_inclined"),
            WitcheryResurrected.identifier("hairy_legged"),
            WitcheryResurrected.identifier("turnip_tonsured"),
            WitcheryResurrected.identifier("captain_incredible"),
            WitcheryResurrected.identifier("tweety_pie"),
        )

        fun getInsanityEffectId(player: Player, tickRate: Float): ResourceLocation {
            val iteration = ((player.tickCount * 20) / (tickRate * EFFECT_INTERVAL)).toInt()
            val effectIndex = iteration % EFFECTS.size

            return EFFECTS[effectIndex]
        }

        fun insanityDescriptionId(id: ResourceLocation): String {
            return makeDescriptionId("effect", id.withPrefix("insanity."))
        }

        @JvmStatic
        fun fakeInsanityDuration(player: Player, tickRate: Float): Int {
            val seconds = (player.tickCount / tickRate).toInt()
            val random = ((seconds * 31) * 25214903917L + 11L) and 281474976710655L

            val baseSeconds = (random shr 16).toInt()

            return abs(baseSeconds) % 36000
        }
    }
}
