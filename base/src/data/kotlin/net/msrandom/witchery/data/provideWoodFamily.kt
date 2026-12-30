package net.msrandom.witchery.data

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.block.wood.WoodFamily
import net.msrandom.witchery.init.WitcheryWoodTypes
import java.util.function.BiConsumer

// TODO Generate via BlockFamilies
fun provideWoodFamily(handle: BiConsumer<ResourceLocation, WoodFamily>) {
    fun handle(woodId: ResourceLocation) {
        fun block(name: String): Block {
            val key = ResourceLocation.fromNamespaceAndPath(woodId.namespace, "${woodId.path}_${name}")

            return BuiltInRegistries.BLOCK.getOptional(key).orElseThrow { IllegalStateException("Missing $key") }
        }

        handle.accept(
            woodId,
            WoodFamily(
                block("log"),
                block("leaves"),
                setOf(
                    block("fence"),
                    block("fence_gate"),
                    block("button"),
                    block("planks"),
                    block("sapling"),
                    block("wood"),
                    // block("stripped_wood"),
                    // block("potted_plant"),
                    // block("sign"),
                    // block("wall_sign"),
                    block("pressure_plate"),
                    block("trapdoor"),
                    block("stairs"),
                    block("slab"),
                    block("door"),
                )
            )
        )
    }

    fun handle(woodType: WitcheryWoodType): Unit =
        handle(WitcheryWoodType.Companion.KEY_MAPPER.inverse().getValue(woodType))

    fun handle(name: String): Unit =
        handle(ResourceLocation.parse(name))

    handle("oak")
    handle("spruce")
    handle("birch")
    handle("jungle")
    handle("acacia")
    handle("dark_oak")

    // handle("crimson")
    // handle("warped")

    handle(WitcheryWoodTypes.ROWAN)
    handle(WitcheryWoodTypes.ALDER)
    handle(WitcheryWoodTypes.HAWTHORN)
}
