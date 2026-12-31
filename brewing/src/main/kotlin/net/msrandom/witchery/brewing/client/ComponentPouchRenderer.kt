package net.msrandom.witchery.brewing.client

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.client.resources.model.ModelResourceLocation
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.item.ComponentPouchItem

class ComponentPouchRenderer private constructor(minecraft: Minecraft): BlockEntityWithoutLevelRenderer(minecraft.blockEntityRenderDispatcher, minecraft.entityModels) {
    private val itemRenderer = minecraft.itemRenderer

    constructor() : this(Minecraft.getInstance())

    override fun renderByItem(
        stack: ItemStack,
        displayContext: ItemDisplayContext,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        val model: BakedModel = currentModel

        // TODO Change when transforms are fixed
        val isOpen = false // model.overrides.overrides.isEmpty()

        poseStack.pushPose()
        poseStack.translate(0.5, 0.5, 0.5)

        try {
            if (!isOpen) {
                renderLayer(closedModel, stack, displayContext, poseStack, buffer, packedLight, packedOverlay)
                return
            }

            val container = ComponentPouchItem.activeContainer(stack)
            val item = container.nonEmptyItems().firstOrNull() ?: ItemStack.EMPTY

            renderLayer(layer1Model, stack, displayContext, poseStack, buffer, packedLight, packedOverlay)

            if (!item.isEmpty) {
                poseStack.pushPose()
                poseStack.scale(1f, 1f, 0.01f)
                // TODO apply transforms based on the display context since it won't look right in non-gui contexts with the GUI context
                itemRenderer.renderStatic(
                    item,
                    ItemDisplayContext.GUI,
                    packedLight,
                    packedOverlay,
                    poseStack,
                    buffer,
                    Minecraft.getInstance().level,
                    0,
                )
                poseStack.popPose()
            }

            renderLayer(layer2Model, stack, displayContext, poseStack, buffer, packedLight, packedOverlay)
        } finally {
            poseStack.popPose()
        }
    }

    private fun renderLayer(
        location: ModelResourceLocation,
        stack: ItemStack,
        displayContext: ItemDisplayContext,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        combinedLight: Int,
        combinedOverlay: Int,
    ) {
        val leftHand = displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
        val modelManager = itemRenderer.itemModelShaper.modelManager
        val model = modelManager.getModel(location)

        itemRenderer.render(
            stack,
            displayContext,
            leftHand,
            poseStack,
            bufferSource,
            combinedLight,
            combinedOverlay,
            model,
        )
    }

    companion object {
        private val id = WitcheryResurrected.identifier("item/component_pouch")

        val closedModel: ModelResourceLocation = ModelResourceLocation.standalone(id.withSuffix("_closed"))

        val layer1Model: ModelResourceLocation = ModelResourceLocation.standalone(id.withSuffix("_open_1"))
        val layer2Model: ModelResourceLocation = ModelResourceLocation.standalone(id.withSuffix("_open_2"))

        private lateinit var currentModel: BakedModel

        @JvmStatic
        fun setCurrentModel(model: BakedModel) {
            currentModel = model
        }
    }
}
