package net.msrandom.witchery.client.shaders

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.config.ConfigManager

class WitcheryPostShader(private val id: ResourceLocation, configModule: ConfigManager.ModuleBuilder? = null) {
    private val location = ResourceLocation.fromNamespaceAndPath(id.namespace, "shaders/post/${id.path}.json")
    private val enabled = configModule?.get("shaders")?.invoke()?.get(id.path, true/*, isClient = true*/)?.get() != false

    fun load() {
        val client = Minecraft.getInstance()
        if (client.isSameThread) {
            if (enabled) {
                val gameRenderer = client.gameRenderer
                if (gameRenderer.currentEffect() != null) {
                    gameRenderer.shutdownEffect()
                }
                gameRenderer.loadEffect(location)
            } else {
                reset()
            }
        }
    }

    override fun equals(other: Any?) = other is WitcheryPostShader && id == other.id
    override fun hashCode() = id.hashCode()

    companion object {
        fun reset() {
            val client = Minecraft.getInstance()
            if (client.isSameThread) {
                client.gameRenderer.checkEntityPostEffect(client.cameraEntity)
            } else {
                RenderSystem.recordRenderCall {
                    client.gameRenderer.checkEntityPostEffect(client.cameraEntity)
                }
            }
        }
    }
}
