package net.msrandom.witchery.vampires.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.pathfinder.PathFinder
import net.minecraft.world.level.pathfinder.PathType
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.hasTrait
import net.msrandom.witchery.util.*
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import java.util.*

class Elle(type: EntityType<Elle>, world: Level) : TamableAnimal(type, world) {
    private var transformCount = 0
    private var foundLava = false

    init {
        setPathfindingMalus(PathType.LAVA, 0f)
        setPathfindingMalus(PathType.DANGER_FIRE, 0f)
        setPathfindingMalus(PathType.DAMAGE_FIRE, 0f)
    }

    override fun createNavigation(level: Level): PathNavigation {
        return object : GroundPathNavigation(this, level) {
            override fun hasValidPathType(pathType: PathType) =
                pathType == PathType.LAVA ||
                pathType == PathType.DAMAGE_FIRE ||
                pathType == PathType.DANGER_FIRE ||
                super.hasValidPathType(pathType)
        }
    }

    override fun registerGoals() {
        super.registerGoals()
        (getNavigation() as GroundPathNavigation).setCanFloat(true)

        goalSelector.addGoal(1, FloatGoal(this))
        goalSelector.addGoal(2, MoveTowardsLavaPosition())

        goalSelector.addGoal(
            3,
            object : FollowOwnerGoal(this, 1.0, 2.0f, 4.0f) {
                override fun canUse() = super.canUse() && !foundLava
            }
        )

        goalSelector.addGoal(4, LookAtPlayerGoal(this, Player::class.java, 8.0f))
    }

    private fun isLavaPool(world: Level, pos: BlockPos): Boolean {
        if (!isLavaPoolColumn(world, pos)) {
            return false
        }

        if (!isLavaPoolColumn(world, pos.east())) {
            return false
        }

        if (!isLavaPoolColumn(world, pos.west())) {
            return false
        }

        if (!isLavaPoolColumn(world, pos.south())) {
            return false
        }

        if (!isLavaPoolColumn(world, pos.north())) {
            return false
        }

        val radius = 6
        val radiusSqr = radius * radius
        for (p in BlockPos.betweenClosed(pos.offset(-radius, 0, -radius), pos.offset(radius, 0, radius))) {
            val dist = pos.distSqr(p)
            if (dist <= radiusSqr && !world.getBlockState(p).isOf(Blocks.LAVA)) {
                return false
            }
        }

        return true
    }

    private fun isLavaPoolColumn(world: Level, pos: BlockPos): Boolean {
        val p = pos.above()
        if (!world.isAir(p) || !world.isAir(p.above())) {
            return false
        }

        repeat(5) {
            if (!world.getBlockState(pos.below(it)).isOf(Blocks.LAVA)) {
                return false
            }
        }

        return true
    }

    override fun customServerAiStep() {
        super.customServerAiStep()

        if (level().isClientSide || tickCount % 10 != 1) {
            return
        }

        if (!foundLava) {
            for (i in 0 until 10) {
                val x = Mth.floor(x + random.nextInt(30) - 15.0)
                val y = Mth.floor(this.boundingBox.minY + random.nextInt(6) - 3.0)
                val z = Mth.floor(z + random.nextInt(30) - 15.0)
                val pos = BlockPos(x, y, z)
                if (isLavaPool(level(), pos)) {
                    foundLava = true
                    restrictTo(pos, 2)
                    break
                }
            }
            return
        }

        if (!isWithinRestriction) {
            return
        }

        ++transformCount
        if (transformCount == 20) {
            val owner = owner
            if (owner is Player) {
                if (!owner.hasTrait(VampiresPlayerTraits.vampirism)) {
                    owner.sendChatMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.summon").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
                }
                level().playSound(null, blockPosition(), TransformationSounds.ENTITY_LILITH_AMBIENT, soundSource, 0.5f, level().randomPitch)
            }
            return
        }

        if (transformCount != 40) {
            return
        }

        transformCount = 0
        playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 0.5f, randomPitch)
        level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
        val lilith = VampireEntities.lilith.create(level())!!
        val owner = owner
        lilith.setPersistenceRequired()
        lilith.copyPosition(this)
        lilith.finalizeSpawn(level() as ServerLevelAccessor, level().getCurrentDifficultyAt(lilith.blockPosition()), MobSpawnType.MOB_SUMMONED, null)
        discard()
        level().addFreshEntity(lilith)
        lilith.level().levelEvent(LevelEvent.SOUND_DRAGON_FIREBALL, lilith.blockPosition(), 0)
        if (owner is Player) {
            lilith.summoner = owner
            owner.sendChatMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.summon2").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
            level().playSound(null, lilith.blockPosition(), TransformationSounds.ENTITY_LILITH_AMBIENT, soundSource, 0.5f, level().randomPitch)
        }
        level().explode(lilith, lilith.x, lilith.y, lilith.z, 6.0f, Level.ExplosionInteraction.MOB)
        return
    }

    override fun isFood(stack: ItemStack) = false

    override fun decreaseAirSupply(air: Int) = air
    override fun getBaseExperienceReward() = 0

    override fun handleEntityEvent(id: Byte) {
        if (id == EntityEvent.STOP_ATTACKING) {
            repeat(20) {
                level().addParticle(ParticleTypes.INSTANT_EFFECT, x + random.nextDouble() * 2 - 1, y + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0.0, 0.0, 0.0)
            }
        } else {
            super.handleEntityEvent(id)
        }
    }

    override fun getBreedOffspring(level: ServerLevel, otherParent: AgeableMob) = null

    inner class MoveTowardsLavaPosition : Goal() {
        private val speedModifier = 2.0

        init {
            flags = EnumSet.of(Flag.MOVE)
        }

        override fun canUse() = !isWithinRestriction

        override fun canContinueToUse() = !navigation.isDone

        override fun start() {
            navigation.moveTo(restrictCenter.x + 0.5, restrictCenter.y + 1.0, restrictCenter.z + 0.5, speedModifier)
        }
    }
}
