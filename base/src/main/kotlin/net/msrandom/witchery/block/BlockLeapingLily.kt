package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.WaterlilyBlock
import net.minecraft.world.level.block.state.BlockState

class BlockLeapingLily(properties: Properties) : WaterlilyBlock(properties) {
    override fun entityInside(state: BlockState, world: Level, pos: BlockPos, entity: Entity) {
        if (!world.isClientSide && entity is LivingEntity) {
            if (!entity.hasEffect(MobEffects.MOVEMENT_SPEED)) {
                entity.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SPEED, 10, 0))
            }
            if (!entity.hasEffect(MobEffects.JUMP)) {
                entity.addEffect(MobEffectInstance(MobEffects.JUMP, 10, 4))
            }
        }
    }
}
