package net.msrandom.witchery.client.resources

import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.server.packs.resources.ResourceProvider
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.client.event.RegisterShadersEvent
import org.apache.logging.log4j.LogManager
import java.io.IOException

object WitcheryShaderReloader {
    private val LOGGER = LogManager.getLogger()

    lateinit var sunGrenadeExplosionShader: ShaderInstance
        private set

    lateinit var talismanPlacingShader: ShaderInstance
        private set

    lateinit var mysticBranchLinesShader: ShaderInstance
        private set

    lateinit var barrierShader: ShaderInstance
        private set

    lateinit var creatureSacrificeShader: ShaderInstance
        private set

    lateinit var handDrawnBook: ShaderInstance
        private set

    var bloomPostShader: PostChain? = null
        private set

    var lightSourcesRenderTarget: RenderTarget? = null
        private set

    @JvmField
    val LIGHT_SOURCES_OUTPUT = RenderStateShard.OutputStateShard(
        "light_sources",
        {
            lightSourcesRenderTarget?.bindWrite(true)
        },
        {
            Minecraft.getInstance().mainRenderTarget.bindWrite(true)
        },
    )

    fun registerShaders(event: RegisterShadersEvent) {
        bloomPostShader?.close()

        val client = Minecraft.getInstance()
        val resourceProvider = event.resourceProvider

        event.registerShader(
            loadShader(
                resourceProvider,
                "sun_grenade_explosion",
                DefaultVertexFormat.POSITION_TEX_COLOR,
            )
        ) {
            sunGrenadeExplosionShader = it
        }

        event.registerShader(loadShader(resourceProvider, "talisman_placing", DefaultVertexFormat.BLOCK)) {
            talismanPlacingShader = it
        }

        event.registerShader(
            loadShader(
                resourceProvider,
                "mystic_branch_lines",
                DefaultVertexFormat.POSITION_TEX_COLOR,
            )
        ) {
            mysticBranchLinesShader = it
        }

        event.registerShader(loadShader(resourceProvider, "barrier", DefaultVertexFormat.BLOCK)) {
            barrierShader = it
        }

        event.registerShader(loadShader(resourceProvider, "creature_sacrifice", DefaultVertexFormat.POSITION_TEX)) {
            creatureSacrificeShader = it
        }

        event.registerShader(loadShader(resourceProvider, "hand_drawn_book", DefaultVertexFormat.POSITION_TEX)) {
            handDrawnBook = it
        }

        val bloomShaderId = WitcheryResurrected.identifier("shaders/post/bloom.json")

        try {
            bloomPostShader =
                PostChain(client.textureManager, client.resourceManager, client.mainRenderTarget, bloomShaderId).apply {
                    resize(client.window.width, client.window.height)
                    lightSourcesRenderTarget = getTempTarget("light_sources")
                }
        } catch (exception: IOException) {
            LOGGER.warn("Failed to load shader: $bloomShaderId", exception)
            bloomPostShader = null
            lightSourcesRenderTarget = null
        } catch (exception: JsonSyntaxException) {
            LOGGER.warn("Failed to load shader: $bloomShaderId", exception)
            bloomPostShader = null
            lightSourcesRenderTarget = null
        }
    }

    private fun loadShader(resourceProvider: ResourceProvider, name: String, vertexFormat: VertexFormat) =
        ShaderInstance(
            resourceProvider,
            WitcheryResurrected.identifier(name),
            vertexFormat,
        )

    fun cleanup() {
        bloomPostShader?.close()
    }
}
