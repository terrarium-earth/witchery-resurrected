package net.msrandom.witchery.client.shaders

import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.RenderType
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.resources.WitcheryShaderReloader
import net.msrandom.witchery.client.resources.WitcheryShaderReloader.talismanPlacingShader
import java.util.Objects

object WitcheryRenderTypes {
    @JvmField
    val BARRIER_RENDER_TYPE: RenderType.CompositeRenderType = RenderType.create(
        "${WitcheryResurrected.MOD_ID}_barrier",
        DefaultVertexFormat.BLOCK,
        VertexFormat.Mode.QUADS,
        (1 shl 18) or (1 shl 19),
        true,
        true,
        RenderType.CompositeState.builder()
            .setLightmapState(RenderType.LIGHTMAP)
            .setShaderState(RenderStateShard.ShaderStateShard(WitcheryShaderReloader::barrierShader))
            .setTextureState(RenderType.BLOCK_SHEET_MIPPED)
            .setTransparencyState(
                RenderStateShard.TransparencyStateShard(
                "barrier_transparency",
                {
                    RenderSystem.enableBlend();
                    RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA)
                },
                {
                    RenderSystem.disableBlend();
                    RenderSystem.defaultBlendFunc();
                }
            ))
            .setOutputState(WitcheryShaderReloader.LIGHT_SOURCES_OUTPUT)
            .createCompositeState(true)
    )

    fun talismanPlacingHighlight(correct: Boolean): RenderType.CompositeRenderType = RenderType.create(
        "${WitcheryResurrected.MOD_ID}_talisman_placing_highlight",
        DefaultVertexFormat.BLOCK,
        VertexFormat.Mode.QUADS,
        (1 shl 18) or (1 shl 19),
        true,
        true,
        RenderType.CompositeState.builder()
            .setLightmapState(RenderType.LIGHTMAP)
            .setShaderState(TalismanPlacingStateShard(correct))
            .setTextureState(RenderType.BLOCK_SHEET_MIPPED)
            .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
            .createCompositeState(true)
    )

    class TalismanPlacingStateShard(private val correct: Boolean) : RenderStateShard.ShaderStateShard(
        { talismanPlacingShader }
    ) {
        override fun setupRenderState() {
            talismanPlacingShader.safeGetUniform("Correctness").set(if (correct) 1f else 0f)

            super.setupRenderState()
        }

        override fun equals(state: Any?) = state is TalismanPlacingStateShard && state.correct == correct
        override fun hashCode() = Objects.hash(name, correct)
    }
}
