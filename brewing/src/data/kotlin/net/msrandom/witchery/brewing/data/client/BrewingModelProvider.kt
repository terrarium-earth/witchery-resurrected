package net.msrandom.witchery.brewing.data.client

import net.minecraft.data.PackOutput
import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.ItemModelGenerators
import net.minecraft.data.models.model.TexturedModel
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.data.client.CustomModelProvider
import java.util.stream.Stream

class BrewingModelProvider(output: PackOutput) : CustomModelProvider(output) {
    override fun provideBlockModels(generators: BlockModelGenerators) {
        val texturedModel = TexturedModel.CUBE[Blocks.ICE]

        generators.BlockFamilyProvider(texturedModel.mapping)
            .stairs(BrewingBlocks.perpetualIceStairs)
            .fence(BrewingBlocks.perpetualIceFence)
            .fenceGate(BrewingBlocks.perpetualIceFenceGate)
            .pressurePlate(BrewingBlocks.perpetualIcePressurePlate)
    }

    override fun provideItemModels(generators: ItemModelGenerators) {}

    override fun requiredBlocks(): Stream<Block> = Stream.of(
        BrewingBlocks.perpetualIceStairs,
        BrewingBlocks.perpetualIceSlab,
        BrewingBlocks.perpetualIceFenceGate,
        BrewingBlocks.perpetualIcePressurePlate,
    )
}
