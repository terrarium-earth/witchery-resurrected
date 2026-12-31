package net.msrandom.witchery.client.transformation

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.model.EntityModel
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EntityType

abstract class EntityFormRenderer<E : LivingEntity, R : LivingEntityRenderer<E, out EntityModel<E>>>(
    private val entityType: EntityType<out E>,
    @Suppress("UNCHECKED_CAST")
    private val renderFactory: (EntityRenderDispatcher) -> R = { Minecraft.getInstance().entityRenderDispatcher.renderers[entityType] as R },
) :
    CreatureFormProxyRenderer<R>() {
    protected lateinit var proxyEntity: E
    protected lateinit var proxyGuiEntity: E
    private var tick = 0

    override fun render(player: AbstractClientPlayer, renderer: PlayerRenderer, poseStack: PoseStack, partialTicks: Float, packedLight: Int, buffer: MultiBufferSource, gui: Boolean, fakeMovement: Boolean) {
        super.render(player, renderer, poseStack, partialTicks, packedLight, buffer, gui, fakeMovement)

        val entity = if (fakeMovement) {
            handleGuiRendering(player)
            proxyGuiEntity
        } else {
            syncPlayer(player, gui)
            proxyEntity
        }

        proxyRenderer.render(entity, getYaw(entity, gui || fakeMovement, partialTicks), partialTicks, poseStack, buffer, packedLight)
    }

    override fun setProxyRenderer(renderer: PlayerRenderer) {
        proxyRenderer = renderFactory(Minecraft.getInstance().entityRenderDispatcher)
    }

    protected open fun handleGuiRendering(player: Player) {
        if (!::proxyGuiEntity.isInitialized) {
            proxyGuiEntity = entityType.create(player.level())!!
        } else if (proxyGuiEntity.level() !== player.level()) {
            proxyGuiEntity.setLevel(player.level())
        }

        proxyGuiEntity.walkAnimation.update(0.3f, 1f)
        proxyGuiEntity.walkAnimation.position = tick++ / 5f
        proxyGuiEntity.yHeadRot = 0f

        if (shouldRenderArm()) {
            proxyGuiEntity.setItemInHand(InteractionHand.MAIN_HAND, player.mainHandItem)
            proxyGuiEntity.setItemInHand(InteractionHand.OFF_HAND, player.offhandItem)
            proxyGuiEntity.stopUsingItem()
        }
    }

    protected open fun syncPlayer(player: Player, gui: Boolean) {
        if (!::proxyEntity.isInitialized) {
            proxyEntity = entityType.create(player.level())!!
        } else if (proxyEntity.level() !== player.level()) {
            proxyEntity.setLevel(player.level())
        }

        proxyEntity.setPos(player.x, player.y, player.z)
        proxyEntity.xOld = player.xOld
        proxyEntity.yOld = player.yOld
        proxyEntity.zOld = player.zOld
        proxyEntity.deltaMovement = player.deltaMovement
        proxyEntity.zza = player.zza
        proxyEntity.xxa = player.xxa
        proxyEntity.setOnGround(player.onGround())
        proxyEntity.xo = player.xo
        proxyEntity.yo = player.yo
        proxyEntity.zo = player.zo
        proxyEntity.xRot = player.xRot
        // proxyEntity.rotA = player.rotA
        // proxyEntity.timeOffs = player.timeOffs
        proxyEntity.yRot = player.yRot
        proxyEntity.yHeadRot = player.yHeadRot
        proxyEntity.xRotO = player.xRotO
        proxyEntity.yRotO = player.yRotO
        proxyEntity.yHeadRotO = player.yHeadRotO
        proxyEntity.walkAnimation = player.walkAnimation
        proxyEntity.swinging = player.swinging
        proxyEntity.attackAnim = player.attackAnim
        proxyEntity.oAttackAnim = player.oAttackAnim
        proxyEntity.yBodyRot = player.yBodyRot
        proxyEntity.yBodyRotO = player.yBodyRotO
        proxyEntity.tickCount = player.tickCount
        // proxyEntity.removed = false
        proxyEntity.hurtMarked = player.hurtMarked
        proxyEntity.isShiftKeyDown = player.isShiftKeyDown
        proxyEntity.isSprinting = player.isSprinting
        proxyEntity.isInvisible = player.isInvisible
        proxyEntity.pose = player.pose
        proxyEntity.swimAmount = player.getSwimAmount(1.0f)
        proxyEntity.swimAmountO = player.getSwimAmount(0.0f)
        proxyEntity.fallFlyTicks = player.fallFlyingTicks

        if (shouldRenderArm()) {
            if (shouldRenderItems(InteractionHand.MAIN_HAND)) {
                proxyEntity.setItemInHand(InteractionHand.MAIN_HAND, player.mainHandItem)
            }

            if (shouldRenderItems(InteractionHand.OFF_HAND)) {
                proxyEntity.setItemInHand(InteractionHand.OFF_HAND, player.offhandItem)
            }

            if (player.swinging) {
                proxyEntity.setLivingEntityFlag(2, player.usedItemHand == InteractionHand.OFF_HAND)
            } else {
                proxyEntity.stopUsingItem()
            }
        }
    }

    protected fun prepareArmRendering(player: Player, delta: Float) {
        if (!::proxyEntity.isInitialized) {
            proxyEntity = entityType.create(player.level())!!
        } else if (proxyEntity.level() !== player.level()) {
            proxyEntity.setLevel(player.level())
        }

        proxyRenderer.model.prepareMobModel(proxyEntity, 0f, 0f, delta)
        proxyRenderer.model.setupAnim(proxyEntity, 0f, 0f, 0f, 0f, 0f)
    }
}
