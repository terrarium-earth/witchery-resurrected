package net.msrandom.witchery.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.control.FlyingMoveControl
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.goal.TemptGoal
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.entity.ai.FlyingRandomStrollGoal
import net.msrandom.witchery.init.WitcheryParticles.naturePower
import net.msrandom.witchery.particle.NaturePowerParticleOptions

class EntityWanderingSpirit(type: EntityType<out EntityWanderingSpirit?>, world: Level) : PathfinderMob(type, world), ColoredSpiritEntity {
    init {
        moveControl = FlyingMoveControl(this, 10, true)
        getNavigation().setCanFloat(true)
    }

    override fun registerGoals() {
        super.registerGoals()

        goalSelector.addGoal(0, TemptGoal(this, 0.6, TEMPTATIONS, true))
        goalSelector.addGoal(1, FlyingRandomStrollGoal(this, 0.5))
    }

    override fun causeFallDamage(fallDistance: Float, multiplier: Float, source: DamageSource) = false
    override fun checkFallDamage(y: Double, onGround: Boolean, state: BlockState, pos: BlockPos) {}
    override fun removeWhenFarAway(distanceToClosestPlayer: Double) = true
    override fun createNavigation(world: Level) = FlyingPathNavigation(this, world)
    override fun decreaseAirSupply(air: Int) = air

    override fun tick() {
        super.tick()
        if (level().isClientSide) {
            addParticle()
        }
    }

    private fun addParticle() {
        level().addParticle(
            NaturePowerParticleOptions(naturePower, color, 10, -0.1f),
            x + random.nextDouble() * bbWidth - bbWidth * 0.5,
            y + random.nextDouble() * 0.2 + 0.1,
            z + random.nextDouble() * bbWidth - bbWidth * 0.5,
            0.0, 0.0, 0.0,
        )
    }

    override fun getAmbientSoundInterval() = super.getAmbientSoundInterval() * 2
    override fun getAmbientSound() = null
    override fun getHurtSound(damageSource: DamageSource) = null
    override fun getDeathSound() = null
    override fun mobInteract(player: Player, hand: InteractionHand) = InteractionResult.FAIL

    companion object {
        private val TEMPTATIONS: Ingredient = Ingredient.of() // todo (release) focused will
    }
}
