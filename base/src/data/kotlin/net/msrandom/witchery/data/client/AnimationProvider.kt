package net.msrandom.witchery.data.client

import net.minecraft.client.animation.AnimationDefinition
import net.minecraft.core.HolderLookup
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.client.entity.animation.json.AnimationParser
import java.util.concurrent.CompletableFuture

abstract class AnimationProvider(
    output: PackOutput,
    private val lookupProvider: CompletableFuture<HolderLookup.Provider>,
) : DataProvider {
    private val pathProvider = output.createPathProvider(
        PackOutput.Target.RESOURCE_PACK,
        "neoforge/animations/entity",
    )

    private val animations = hashMapOf<ResourceLocation, AnimationDefinition>()

    fun add(id: ResourceLocation, animation: AnimationDefinition) {
        animations[id] = animation
    }

    abstract fun gather(lookupProvider: HolderLookup.Provider)

    override fun run(output: CachedOutput): CompletableFuture<*> = lookupProvider.thenComposeAsync { registries ->
        gather(registries)

        val futures = animations.map { (id, animation) ->
            DataProvider.saveStable(
                output,
                registries,
                AnimationParser.CODEC,
                animation,
                pathProvider.json(id),
            )
        }

        CompletableFuture.allOf(*futures.toTypedArray())
    }

    override fun getName() = "Animations"
}
