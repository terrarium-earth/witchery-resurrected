package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isOf

class PotionErosion : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (targetEntity.level().random.nextInt(Mth.ceil(5.0 / effectScale)) == 0) {
            targetEntity.hurt(targetEntity.damageSources().thrown(source, thrower), Mth.ceil(effectScale * 8.0).toFloat())
        }

        for (slot in EquipmentSlot.values()) {
            val stack = targetEntity.getItemBySlot(slot)
            if (!stack.isEmpty && stack.isDamageableItem) {
                val damageValue = Mth.ceil((50.0 + targetEntity.level().random.nextInt(25)) * effectScale)
                stack.hurtAndBreak(damageValue, targetEntity, slot)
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
        var obsidianCount = 0
        for (r in radius downTo 1) {
            val depth = radius - r
            filled(r - 1) { x, y ->
                val point = position.offset(x, -depth, y)
                val state = world.getBlockState(point)
                if (world.isBlockBreakable(permissionEntity, playerThrown, point, state) && world.allowedToSet(permissionEntity, playerThrown, point, state)) {
                    world.removeBlock(point, false)
                    world.addNewParticles(ParticleTypes.SPLASH, point.x.toDouble(), point.y.toDouble(), point.z.toDouble(), 0.0, 20, 0.5, 0.5)
                    if (state.isOf(Blocks.OBSIDIAN)) ++obsidianCount
                }
            }
        }
        world.playSound(null, position, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0f, 2.0f)
        world.addFreshEntity(ItemEntity(world, position.x + 0.5, position.y.toDouble(), position.z + 0.5, ItemStack(Blocks.OBSIDIAN, obsidianCount)))
    }

    override fun isInstantenous() = true
}
