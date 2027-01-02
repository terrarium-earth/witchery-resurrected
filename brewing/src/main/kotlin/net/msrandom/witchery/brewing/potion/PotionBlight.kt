package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.tags.BlockTags
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.animal.Cow
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isOf
import net.msrandom.witchery.util.canReplace

class PotionBlight : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        val world = targetEntity.level()
        when (targetEntity) {
            is Villager if world.random.nextInt(10 - amplifier * 2) == 0 -> {
                val zombieVillager = EntityType.ZOMBIE_VILLAGER.create(world)!!
                zombieVillager.copyPosition(targetEntity)
                targetEntity.discard()
                zombieVillager.finalizeSpawn(world as ServerLevelAccessor, world.getCurrentDifficultyAt(zombieVillager.blockPosition()), MobSpawnType.CONVERSION, null)
                zombieVillager.villagerData = targetEntity.villagerData
                if (targetEntity.isBaby) {
                    zombieVillager.isBaby = true
                }
                world.addFreshEntity(zombieVillager)
                world.levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, zombieVillager.blockPosition(), 0)
            }

            is Cow if world.random.nextInt(20 - amplifier * 3) == 0 -> {
                val mooshroom = EntityType.MOOSHROOM.create(world)!!
                mooshroom.copyPosition(targetEntity)
                targetEntity.discard()
                mooshroom.finalizeSpawn(world as ServerLevelAccessor, world.getCurrentDifficultyAt(mooshroom.blockPosition()), MobSpawnType.CONVERSION, null)
                world.addFreshEntity(mooshroom)
                world.levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, mooshroom.blockPosition(), 0)
            }

            is Animal if world.random.nextInt(if (amplifier > 1) 2 else 3) == 0 -> {
                targetEntity.hurt(world.damageSources().magic(), 20.0f)
            }
        }
    }

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        effectScale: Double,
        strengthModifier: Int
    ) {
        val start = if (canReplace(world, position, permissionEntity, playerThrown)) {
            position.below()
        } else {
            position
        }

        filled(radius - 1) { x, y ->
            val point = start.offset(x, 1, y)
            if (world.isBlockBreakable(permissionEntity, playerThrown, point)) {
                val state = world.getBlockState(point)
                val stateBelow = world.getBlockState(point.below())
                if (state.isOf(Blocks.SHORT_GRASS)) {
                    world.removeBlock(point, false)
                    blightGround(world, point.below(), stateBelow)
                } else if (state.`is`(BlockTags.FLOWERS) || state.isOf(Blocks.CARROTS) || state.isOf(Blocks.WHEAT) || state.isOf(Blocks.POTATOES) || state.isOf(Blocks.PUMPKIN_STEM) || state.isOf(Blocks.MELON_STEM) || state.isOf(Blocks.MELON) || state.isOf(Blocks.PUMPKIN)) {
                    world.setBlock(point, Blocks.DEAD_BUSH.defaultBlockState(), Block.UPDATE_ALL)
                    blightGround(world, point.below(), stateBelow)
                } else if (state.isOf(Blocks.FARMLAND)) {
                    world.setBlock(point, Blocks.SAND.defaultBlockState(), Block.UPDATE_ALL)
                } else if (state.isSolid) {
                    blightGround(world, point, state)
                } else if (stateBelow.isSolid) {
                    blightGround(world, point.below(), stateBelow)
                }
            }
        }
    }

    private fun blightGround(world: Level, pos: BlockPos, below: BlockState) {
        if (below.isOf(Blocks.DIRT) || below.isOf(Blocks.GRASS_BLOCK) || below.isOf(Blocks.MYCELIUM) || below.isOf(Blocks.FARMLAND)) {
            val random = world.random.nextInt(5)
            if (random == 0) {
                world.setBlock(pos, Blocks.SAND.defaultBlockState(), Block.UPDATE_ALL)
            } else if (random == 1) {
                world.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL)
            }
        }
    }

    override fun isInstantenous() = true
}
