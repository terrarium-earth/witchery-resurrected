package net.msrandom.witchery.brewing.block

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.msrandom.witchery.block.CustomLevelLiquidBlock
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities
import net.msrandom.witchery.brewing.fluid.BrewingFluids
import net.msrandom.witchery.brewing.fluid.LiquidBrewFluid
import java.util.function.Consumer

class BlockLiquidBrew(properties: Properties) : CustomLevelLiquidBlock(BrewingFluids.liquidBrew, properties),
    EntityBlock {
    override val levelProperty: IntegerProperty
        get() = LiquidBrewFluid.LEVEL

    public override fun triggerEvent(state: BlockState, level: Level, pos: BlockPos, id: Int, param: Int): Boolean {
        super.triggerEvent(state, level, pos, id, param)
        val entity = level.getBlockEntity(pos)
        return entity != null && entity.triggerEvent(id, param)
    }

    override fun entityInside(state: BlockState, level: Level, pos: BlockPos, entity: Entity) {
        if ((entity !is LivingEntity) || level.isClientSide || level.random.nextInt(10) != 0) {
            return
        }

        val liquid = BrewingTileEntities.liquidBrew.getBlockEntity(level, pos) ?: return

        val thrower = liquid.thrower
        liquid.brewData!!.effects.forEach(Consumer { effect: ItemBrewEffectInstance? ->
            effect!!.weaklyAffectEntity(
                null,
                thrower,
                entity,
                0.25,
                1.0
            )
        })
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity? {
        return BrewingTileEntities.liquidBrew.create(pos, state)
    }
}
