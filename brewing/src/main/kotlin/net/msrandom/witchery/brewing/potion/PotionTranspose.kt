package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.actions.TriggerEntityRitualBrewAction
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.actions.effects.isCauldronRitualCircleGlyph
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.brewing.potions.PotionEnderInhibition
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isAir

class PotionTranspose : MobEffect(MobEffectCategory.BENEFICIAL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun isInstantenous() = true

    override fun validRitualCircles(cauldron: AbstractTileEntityWitchCauldron, mainTarget: GlobalPos) =
        isCauldronRitualCircleGlyph(
            cauldron.targetLevel(mainTarget),
            mainTarget.pos,
            3,
            WitcheryBlocks.GLYPH_OTHERWHERE,
        )

    override fun applyInstantenousEffect(
        source: Entity?,
        thrower: Entity?,
        targetEntity: LivingEntity,
        amplifier: Int,
        effectScale: Double,
    ) {
        if (PotionEnderInhibition.canTeleport(targetEntity, amplifier)) {
            val impactLocation = if (source !== thrower && source != null) {
                source.blockPosition()
            } else {
                null
            }

            val pos = if (impactLocation != null) {
                BlockPos(impactLocation)
            } else {
                targetEntity.blockPosition()
            }

            teleportAway(targetEntity.level(), pos, targetEntity, amplifier * 10 + 10)
        }
    }

    override fun entityRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerEntityRitualBrewAction.Ritual.Data,
        victim: LivingEntity,
        amplifier: Int
    ) {
        if (PotionEnderInhibition.canTeleport(victim, 3)) {
            val target = ritualData.mainTarget(cauldron)
            TeleportationUtil.teleport(target.pos, target.dimension, victim);
        }
    }

    override fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        amplifier: Int
    ): CauldronRitualStatus? {
        val position = GlobalPos.of(cauldron.level!!.dimension(), cauldron.blockPos)
        val source = ritualData.ritualTargets.getOrElse(0) { position }
        val target = ritualData.ritualTargets.getOrElse(1) { position }
        val permissionEntity = cauldron.ritualInitiator

        val sourceWorld = cauldron.targetLevel(source)
            ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        val targetWorld = cauldron.targetLevel(target)
            ?: return CauldronRitualStatus.failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        val radius = 3

        repeat(radius) { y ->
            for (x in -radius..radius) {
                for (z in -radius..radius) {
                    if (x * x + z * z < radius * radius) {
                        val sourcePosition = source.pos.offset(x, y, z)
                        val targetPosition = target.pos.offset(x, y, z)
                        val sourceBlock = sourceWorld.getBlockState(sourcePosition)
                        val targetBlock = targetWorld.getBlockState(targetPosition)
                        if (
                            sourceBlock.getDestroySpeed(sourceWorld, sourcePosition) != -1.0f &&
                            targetBlock.getDestroySpeed(targetWorld, targetPosition) != -1.0f &&
                            sourceWorld.allowedToSet(permissionEntity, sourcePosition, sourceBlock) &&
                            targetWorld.allowedToSet(permissionEntity, targetPosition, targetBlock) &&
                            sourceWorld.isBlockBreakable(permissionEntity, sourcePosition, sourceBlock) &&
                            targetWorld.isBlockBreakable(permissionEntity, targetPosition, targetBlock)
                        ) {
                            targetWorld.setBlock(targetPosition, sourceBlock, 3)
                            sourceWorld.removeBlock(sourcePosition, false)
                        }
                    }
                }
            }
        }

        return null
    }

    private fun teleportAway(world: Level, pos: BlockPos, entity: LivingEntity, range: Int) {
        var pos = pos
        if (!world.isClientSide) {
            val doubleDistance = range * 2
            for (i in 0 until 3) {
                pos = pos.offset(
                    world.random.nextInt(doubleDistance) - range,
                    0,
                    world.random.nextInt(doubleDistance) - range
                )
                val maxY = (pos.y + 64).coerceAtMost(250)
                while (!world.getBlockState(pos).isSolid && pos.y >= 0) {
                    pos = pos.below()
                }
                while ((
                            !world.getBlockState(pos).isSolid ||
                                    world.getBlockState(pos).getDestroySpeed(world, pos) != -1f ||
                                    !world.isAir(pos.above()) ||
                                    !world.isAir(pos.above(2)) ||
                                    !world.isAir(pos.above(3))
                            ) &&
                    pos.y < maxY
                ) {
                    pos = pos.above()
                }
                if (pos.y in 1 until maxY) {
                    TeleportationUtil.teleport(pos.above(), world.dimension(), entity)
                    break
                }
            }
        }
    }

    /*
    @Override
    public void drawPage(int page, int baseHeight, @NotNull DrawCallback drawCentered) {
        if (page == 2) {
            RenderSystem.color4f(1f, 1f, 1f, 1f);
            Minecraft.getInstance().getTextureManager().bind(CIRCLE);
            drawCentered.invoke(baseHeight, 32, 32);
        }
    }*/

    companion object {
        private val CIRCLE = WitcheryResurrected.identifier("textures/gui/circles_mpurple.png")
    }
}
