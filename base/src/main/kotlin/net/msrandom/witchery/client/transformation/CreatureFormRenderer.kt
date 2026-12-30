package net.msrandom.witchery.client.transformation

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceKey
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.HumanoidArm
import net.msrandom.witchery.client.shaders.WitcheryPostShader
import net.msrandom.witchery.transformation.PlayerForm
import org.jetbrains.annotations.Contract

internal object PlayerFormRenderingRegistry {
    private val RENDERERS = HashMap<ResourceKey<PlayerForm>, CreatureFormRenderer>(5)

    @JvmStatic
    operator fun get(form: Holder<PlayerForm>) = RENDERERS.getValue(form.key!!)

    @JvmStatic
    inline operator fun set(form: ResourceKey<PlayerForm>, renderer: () -> CreatureFormRenderer) {
        RENDERERS[form] = renderer()
    }
}

interface CreatureFormRenderer {
    val shader: WitcheryPostShader?
        get() = null

    /**
     * Renders the player with the proxy renderer
     * @param player The player to render
     * @param renderer The player's normal renderer
     * @param partialTicks Minecraft's delta/partial ticks
     * @param gui If the player is being rendered in a gui
     */
    fun render(player: AbstractClientPlayer, renderer: PlayerRenderer, poseStack: PoseStack, partialTicks: Float, packedLight: Int, buffer: MultiBufferSource, gui: Boolean, fakeMovement: Boolean = false)

    /**
     * @return If the arm or item held should be rendered
     */
    @Contract(pure = true)
    fun shouldRenderArm() = true

    @Contract(pure = true)
    fun shouldRenderItems(hand: InteractionHand): Boolean = true

    /**
     * Renders the arm associated with the renderer.
     * @param player Player
     * @param hand LEFT or RIGHT hand to allow rendering the correct model part
     * @param equipProgress use progress
     * @param attackAnim hit progress
     */
    fun renderArm(
        player: AbstractClientPlayer,
        renderer: PlayerRenderer,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        hand: HumanoidArm,
        equipProgress: Float,
        attackAnim: Float,
        packedLight: Int,
        partialTicks: Float
    ) {}
}
