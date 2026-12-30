package net.msrandom.witchery.rite.effect

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.nbt.NbtOps
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.animal.Cow
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.init.items.WitcheryPoppetItems
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.util.checkPlayerPermissions
import kotlin.math.max

class RiteEffectBlight(radius: Int, height: Int) : RiteEffectExpandingEffect(radius, height, true) {
    override val type
        get() = WitcheryRiteEffectTypes.blightCurse

    override fun shouldApply(level: Level, pos: BlockPos, radius: Int, rite: ActiveRite): Boolean {
        val radiusSq = (radius * radius).toDouble()
        val minSq = max(0.0, ((radius - 1) * (radius - 1)).toDouble())

        val player = rite.getActivePlayer(level)

        for (victim in level.players()) {
            val distanceSq = pos.distSqr(victim.blockPosition())
            if (distanceSq > minSq && distanceSq <= radiusSq) {
                if (WitcheryPoppetItems.voodooProtectionActivated(player, ItemStack.EMPTY, victim, 6)) {
                    return false
                }
                if (victim.hasEffect(MobEffects.CONFUSION)) {
                    continue
                }
                victim.addEffect(MobEffectInstance(MobEffects.CONFUSION, 2400, 1))
            }
        }

        val villagers = mutableListOf<Villager>()
        val cows = mutableListOf<Cow>()
        val animals = mutableListOf<Animal>()
        for (entity in (level as ServerLevel).allEntities) {
            if (entity is Villager) {
                val distanceSqr = pos.distSqr(entity.blockPosition())

                if (distanceSqr <= minSq || distanceSqr > radiusSq) {
                    continue
                }

                if (level.random.nextInt(10) != 0) {
                    continue
                }
                villagers.add(entity)
            } else if (entity is Cow) {
                val distanceSqr = pos.distSqr(entity.blockPosition())
                if (distanceSqr <= minSq || distanceSqr > radiusSq) {
                    continue
                }

                if (level.random.nextInt(20) == 0) {
                    cows.add(entity)
                } else {
                    if (level.random.nextInt(3) != 0) {
                        continue
                    }

                    animals.add(entity)
                }
            } else {
                if (entity !is Animal) {
                    continue
                }

                val distanceSqr = pos.distSqr(entity.blockPosition())
                if (distanceSqr <= minSq || distanceSqr > radiusSq || level.random.nextInt(3) != 0) {
                    continue
                }

                animals.add(entity)
            }
        }
        for (zombieWannabe in villagers) {
            val zombie = zombieWannabe.convertTo(EntityType.ZOMBIE_VILLAGER, true)

            if (zombie != null) {

                zombie.finalizeSpawn(
                    level,
                    level.getCurrentDifficultyAt(zombie.blockPosition()),
                    MobSpawnType.CONVERSION,
                    null,
                )

                zombie.villagerData = zombieWannabe.villagerData
                zombie.setGossips(zombieWannabe.gossips.store(NbtOps.INSTANCE))
                zombie.setTradeOffers(zombieWannabe.offers.copy())
                zombie.villagerXp = zombieWannabe.villagerXp

                level.levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, zombie.blockPosition(), 0)
            }
        }
        for (cow in cows) {
            val mooshrom = cow.convertTo(EntityType.MOOSHROOM, true)

            if (mooshrom != null) {
                mooshrom.finalizeSpawn(
                    level as ServerLevelAccessor,
                    level.getCurrentDifficultyAt(mooshrom.blockPosition()),
                    MobSpawnType.CONVERSION,
                    null,
                )

                level.levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, mooshrom.blockPosition(), 0)
            }
        }

        for (animal in animals) {
            animal.hurt(level.damageSources().magic(), 20.0f)
        }

        return true
    }

    override fun updateBlock(
        level: Level,
        pos: BlockPos,
        ritual: ActiveRite,
        currentRadius: Int,
        maxRadius: Float
    ) {
        val below = pos.below()
        val state = level.getBlockState(pos)
        val stateBelow = level.getBlockState(below)

        val player = ritual.findInitiatingPlayer(level)

        if (!level.checkPlayerPermissions(player, pos) || !level.checkPlayerPermissions(player, below)) {
            return
        }

        val curseMastery = ritual.hasCurseMastery(level)

        if (isBlightTarget(state)) {
            level.setBlockAndUpdate(pos, Blocks.DEAD_BUSH.defaultBlockState())
            blightGround(level, below, stateBelow, curseMastery)
        } else if (state.canBeReplaced()) {
            level.removeBlock(pos, false)
            blightGround(level, below, stateBelow, curseMastery)
        } else if (state.`is`(Blocks.FARMLAND)) {
            level.setBlockAndUpdate(pos, Blocks.SAND.defaultBlockState())
        } else if (state.isSolid) {
            blightGround(level, pos, state, curseMastery)
        } else if (stateBelow.isSolid) {
            blightGround(level, below, stateBelow, curseMastery)
        }
    }

    fun blightGround(world: Level, pos: BlockPos, state: BlockState, curseMastery: Boolean) {
        if (!state.`is`(Blocks.DIRT) && !state.`is`(Blocks.GRASS_BLOCK) && !state.`is`(Blocks.MYCELIUM) && !state.`is`(Blocks.FARMLAND)) {
            return
        }

        // TODO Improve chances with bigger coven
        val bound = if (curseMastery) {
            4
        } else {
            5
        }

        val block = when (world.random.nextInt(bound)) {
            0 -> Blocks.SAND
            1 -> Blocks.DIRT
            else -> return
        }

        world.setBlockAndUpdate(pos, block.defaultBlockState())
    }

    companion object {
        val CODEC: MapCodec<RiteEffectBlight> = RecordCodecBuilder.mapCodec {
            commonFields(it).apply(it, ::RiteEffectBlight)
        }

        // TODO Use tag
        fun isBlightTarget(state: BlockState) =
            state.`is`(BlockTags.FLOWERS) || state.`is`(BlockTags.CROPS) || state.`is`(Blocks.PUMPKIN_STEM) || state.`is`(Blocks.MELON_STEM) || state.`is`(Blocks.MELON) || state.`is`(Blocks.PUMPKIN)
    }
}
