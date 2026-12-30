package net.msrandom.witchery.dreams.data.client

import net.minecraft.core.HolderLookup
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.msrandom.witchery.dreams.client.DreamFogColorMatrixReloader
import net.msrandom.witchery.dreams.data.DREAM_MATRIX
import java.util.concurrent.CompletableFuture

class DreamFogColorProvider(
    private val packOutput: PackOutput,
    private val lookupProvider: CompletableFuture<HolderLookup.Provider>,
) : DataProvider {
    override fun run(output: CachedOutput): CompletableFuture<*> = lookupProvider.thenCompose {
        val path = packOutput
            .getOutputFolder(PackOutput.Target.RESOURCE_PACK)
            .resolve(DreamFogColorMatrixReloader.FILE.namespace)
            .resolve(DreamFogColorMatrixReloader.FILE.path)

        DataProvider.saveStable(
            output,
            it,
            DreamFogColorMatrixReloader.CODEC,
            DREAM_MATRIX,
            path,
        )
    }

    override fun getName() = "Spirit World Dream Fog Color Matrix Provider"
}
