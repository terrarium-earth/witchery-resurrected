package net.msrandom.witchery.entity.ai

import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.EntitySpectralFamiliar
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendChatMessage
import net.msrandom.witchery.util.translationComponent
import java.util.*

class SpectralFamiliarFindTargetGoal(private val spectralFamiliar: EntitySpectralFamiliar, private val speed: Double) : Goal() {
    private var ticksSpentSearching = 0
    private var distanceWalked = 0
    private var maxSearchTicks = 0
    private var posFound: BlockPos? = null

    init {
        flags = EnumSet.of(Flag.MOVE, Flag.JUMP)
    }

    override fun canUse(): Boolean {
        val owner = this.spectralFamiliar.owner

        return owner != null &&
            !this.spectralFamiliar.isInSittingPose &&
            this.spectralFamiliar.targetItem != null &&
            this.spectralFamiliar.distanceToSqr(owner) < 100.0 &&
            this.spectralFamiliar.getRandom().nextDouble() <= 0.1 &&
            this.tryFindTarget()
    }

    override fun canContinueToUse(): Boolean {
        val owner = this.spectralFamiliar.owner

        return this.ticksSpentSearching <= this.maxSearchTicks &&
            this.distanceWalked <= 60 &&
            owner != null &&
            this.spectralFamiliar.distanceToSqr(owner) < 100.0 &&
            this.isTarget(posFound!!)
    }

    private fun moveToTarget() {
        val navigation = this.spectralFamiliar.getNavigation()

        val pos = posFound!!

        if (!navigation.moveTo(navigation.createPath(pos.above(), 1), this.speed)) {
            navigation.moveTo(
                pos.x + 0.5,
                spectralFamiliar.y + 1.0,
                pos.z + 0.5,
                this.speed
            )
        }
    }

    override fun start() {
        moveToTarget()
        this.ticksSpentSearching = 0
        this.distanceWalked = 0
        this.maxSearchTicks = this.spectralFamiliar.getRandom().nextInt(this.spectralFamiliar.getRandom().nextInt(1200) + 1200) + 1200
        this.spectralFamiliar.isOrderedToSit = false
    }

    override fun tick() {
        ++this.ticksSpentSearching
        this.spectralFamiliar.isOrderedToSit = false

        val pos = posFound!!
        if (this.spectralFamiliar.distanceToSqr(pos.x + 0.5, this.spectralFamiliar.y, pos.z.toDouble()) > 2.0) {
            moveToTarget()

            ++this.distanceWalked
            return
        } else if (this.spectralFamiliar.isInSittingPose) {
            --this.distanceWalked
            return
        }

        val living = this.spectralFamiliar.owner

        if (living is Player) {
            val message = translationComponent(
                "entity." + WitcheryResurrected.MOD_ID + ".spectral_familiar.found_something",
                spectralFamiliar.blockX,
                spectralFamiliar.blockY,
                spectralFamiliar.blockZ,
            ).withStyle(ChatFormatting.LIGHT_PURPLE)

            spectralFamiliar.level().playSound(
                null,
                living.blockPosition(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                spectralFamiliar.soundSource,
                0.5f,
                spectralFamiliar.randomPitch,
            )

            living.sendChatMessage(message)
        }

        this.spectralFamiliar.clearItemToFind()
        this.spectralFamiliar.isOrderedToSit = true
    }

    private fun tryFindTarget(): Boolean {
        val radius = 4
        val yStart = spectralFamiliar.level().minBuildHeight + 1

        val mobX = spectralFamiliar.blockX
        val mobY = spectralFamiliar.blockY
        val mobZ = spectralFamiliar.blockZ

        for (y in yStart..mobY + radius) {
            for (x in mobX - radius..mobX + radius) {
                for (z in mobZ - radius..mobZ + radius) {
                    val pos = BlockPos(x, y, z)

                    if (!this.isTarget(pos)) {
                        continue
                    }

                    this.posFound = pos
                    return true
                }
            }
        }

        return false
    }

    private fun isTarget(pos: BlockPos) =
        spectralFamiliar.isValidTarget(spectralFamiliar.level().getBlockState(pos))
}
