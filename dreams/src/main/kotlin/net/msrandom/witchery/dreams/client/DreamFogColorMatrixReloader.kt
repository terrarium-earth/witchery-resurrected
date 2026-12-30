package net.msrandom.witchery.dreams.client

import net.msrandom.witchery.dreams.WitcheryDreams
import com.google.gson.JsonParser
import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.msrandom.witchery.dreams.NightmareType
import org.joml.Matrix3d

object DreamFogColorMatrixReloader : ResourceManagerReloadListener {
    @JvmField
    val FILE = WitcheryDreams.identifier("dream_fog_color_matrix.json")

    @JvmField
    val CODEC: Codec<Matrix3d> = NightmareType.COLOR_MATRIX_CODEC.fieldOf("matrix").codec()

    private var colorMatrix: Matrix3d? = null

    fun colorMatrix() =
        colorMatrix ?: throw IllegalStateException("DreamFogColorMatrix has not been reloaded yet")

    override fun onResourceManagerReload(resourceManager: ResourceManager) {
        val resource = resourceManager.getResource(FILE).orElseThrow()

        val json = resource.openAsReader().use(JsonParser::parseReader)

        colorMatrix = CODEC.decode(JsonOps.INSTANCE, json).orThrow.first
    }
}
