package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.monster.ZombieVillager
import net.minecraft.world.item.BoneMealItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LevelEvent
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.tags.FamiliarTags
import kotlin.math.max

class RiteEffectFertility(radius: Int, height: Int) : RiteEffectExpandingEffect(radius, height, false) {
    override val type
        get() = WitcheryRiteEffectTypes.fertility

    override fun updateBlock(
        level: Level,
        pos: BlockPos,
        ritual: ActiveRite,
        currentRadius: Int,
        maxRadius: Float
    ) {
        if (ritual.getActivePlayer(level) == null) {
            return
        }

        val state = level.getBlockState(pos)
        val fertile = state.`is`(BlockTags.DIRT) || state.`is`(Blocks.FARMLAND)
        if (!fertile || level.random.nextInt(5) == 0) {
            BoneMealItem.growCrop(ItemStack(Items.BONE_MEAL), level, pos)
        }
    }

    override fun shouldApply(level: Level, pos: BlockPos, radius: Int, rite: ActiveRite): Boolean {
        val radiusSq = (radius * radius).toDouble()
        val minSq = max(0.0, ((radius - 1) * (radius - 1)).toDouble())

        val curseMastery = rite.hasCurseMastery(level)

        for (victim in level.players()) {
            val distanceSq: Double = pos.distSqr(victim.blockPosition())
            if (distanceSq > minSq && distanceSq <= radiusSq) {
                if (victim.hasEffect(MobEffects.CONFUSION)) {
                    victim.removeEffect(MobEffects.CONFUSION)
                }
                if (victim.hasEffect(MobEffects.BLINDNESS)) {
                    victim.removeEffect(MobEffects.BLINDNESS)
                }
                if (victim.hasEffect(MobEffects.POISON)) {
                    victim.removeEffect(MobEffects.POISON)
                }

                if (!curseMastery) {
                    continue
                }

                victim.addEffect(MobEffectInstance(MobEffects.REGENERATION, 300, 1))
                victim.addEffect(MobEffectInstance(MobEffects.SATURATION, 2400))
            }
        }
        val zombies = mutableListOf<Zombie>()
        for (entity in (level as ServerLevel).allEntities) {
            if (entity is ZombieVillager) {
                val distanceSq2: Double = pos.distSqr(entity.blockPosition())
                if (distanceSq2 <= minSq || distanceSq2 > radiusSq) {
                    continue
                }
                zombies.add(entity)
            }
        }
        for (zombie in zombies) {
            val villager = zombie.convertTo(EntityType.VILLAGER, true)

            if (villager != null) {
                villager.finalizeSpawn(
                    level,
                    level.getCurrentDifficultyAt(zombie.blockPosition()),
                    MobSpawnType.CONVERSION,
                    null
                )

                villager.addEffect(MobEffectInstance(MobEffects.CONFUSION, 200, 0))
                level.levelEvent(LevelEvent.SOUND_DRAGON_FIREBALL, villager.blockPosition(), 0)
            }
        }
        return true
    }

    companion object {
        val CODEC: MapCodec<RiteEffectFertility> = RecordCodecBuilder.mapCodec {
            commonFields(it).apply(it, ::RiteEffectFertility)
        }
    }
}
