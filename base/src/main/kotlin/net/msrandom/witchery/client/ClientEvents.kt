package net.msrandom.witchery.client

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.math.Axis
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap
import net.minecraft.client.Minecraft
import net.minecraft.client.color.block.BlockColor
import net.minecraft.client.color.item.ItemColor
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.BiomeColors
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.player.PlayerRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.StringUtil
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffectUtil
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.FoliageColor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.LegacyRandomSource
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.block.BlockCircleGlyph.Type.Companion.getForPlacement
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.client.gui.book.GuiCircleMagicBook
import net.msrandom.witchery.client.shaders.WitcheryRenderTypes
import net.msrandom.witchery.client.transformation.PlayerFormRenderingRegistry
import net.msrandom.witchery.common.Chant
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.init.*
import net.msrandom.witchery.init.items.WitcheryEquipmentItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.item.ItemEarmuffs.Companion.isHelmWorn
import net.msrandom.witchery.network.PacketChant
import net.msrandom.witchery.potion.PotionInsanity
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.findCircleBlocks
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.translationComponent
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.*
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.event.PlayLevelSoundEvent
import net.neoforged.neoforge.event.TagsUpdatedEvent
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent
import java.util.List
import kotlin.jvm.optionals.getOrNull
import kotlin.random.Random

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryResurrected.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
object ClientEvents {
    private val forcedItemColors = Object2IntOpenHashMap<ItemStack>()
    private val TALISMAN_RANDOM = LegacyRandomSource(Random.nextLong())

    @JvmStatic
    fun withItemColor(stack: ItemStack, color: Int, action: (ItemStack) -> Unit) {
        forcedItemColors.put(stack, color)

        action(stack)

        forcedItemColors.removeInt(stack)
    }

    @SubscribeEvent
    fun onDrawBlockHighlight(event: RenderHighlightEvent.Block) {
        val poseStack = event.poseStack
        val camera = event.camera
        val target = event.target
        val bufferSource = event.multiBufferSource

        val player = camera.entity as Player
        val mainhand = player.mainHandItem

        val stack = if (mainhand.item === WitcheryGeneralItems.CIRCLE_TALISMAN) {
            mainhand
        } else {
            val offhand = player.offhandItem
            if (offhand.item === WitcheryGeneralItems.CIRCLE_TALISMAN) {
                offhand
            } else {
                return
            }
        }

        val circles = stack.getOrDefault(WitcheryComponents.circles, emptyList())

        if (circles.isEmpty()) {
            return
        }

        TALISMAN_RANDOM.setSeed(target.blockPos.asLong())

        val dispatcher = Minecraft.getInstance().blockRenderer
        val direction = target.direction
        val position = camera.position
        val x = position.x()
        val y = position.y()
        val z = position.z()

        val center = if (player.level().getBlockState(target.blockPos).block === WitcheryBlocks.HEART_GLYPH) {
            target.blockPos.below()
        } else {
            target.blockPos
        }

        for (circle in circles) {
            val positions = mutableListOf<BlockPos>()
            var correct = true

            findCircleBlocks(center, circle.size) { position: BlockPos ->
                positions.add(position.immutable())

                if (correct && !circle.glyph.defaultBlockState().canSurvive(player.level(), position.above())) {
                    correct = false
                }

                true
            }

            poseStack.pushPose()
            poseStack.translate(
                -x + direction.stepX,
                -y + direction.stepY + 0.01,
                -z + direction.stepZ
            )

            val state = if (circle.glyph.defaultBlockState().properties.contains(BlockCircleGlyph.GLYPH)) {
                circle.glyph.defaultBlockState().setValue(BlockCircleGlyph.GLYPH, getForPlacement(TALISMAN_RANDOM))
            } else {
                circle.glyph.defaultBlockState()
            }

            poseStack.pushPose()

            poseStack.translate(
                center.x.toFloat(),
                center.y.toFloat(),
                center.z.toFloat(),
            )

            dispatcher.modelRenderer.tesselateBlock(
                player.level(),
                dispatcher.getBlockModel(WitcheryBlocks.HEART_GLYPH.defaultBlockState()),
                WitcheryBlocks.HEART_GLYPH.defaultBlockState(),
                center.above(),
                poseStack,
                bufferSource.getBuffer(WitcheryRenderTypes.talismanPlacingHighlight(correct)),
                false,
                TALISMAN_RANDOM,
                TALISMAN_RANDOM.nextLong(),
                OverlayTexture.NO_OVERLAY,
            )

            poseStack.popPose()

            for (position in positions) {
                poseStack.pushPose()
                poseStack.translate(
                    position.x.toFloat(),
                    position.y.toFloat(),
                    position.z.toFloat(),
                )

                val state = if (circle.glyph.defaultBlockState().properties.contains(BlockCircleGlyph.GLYPH)) {
                    circle.glyph.defaultBlockState().setValue(BlockCircleGlyph.GLYPH, getForPlacement(TALISMAN_RANDOM))
                } else {
                    circle.glyph.defaultBlockState()
                }

                dispatcher.modelRenderer.tesselateBlock(
                    player.level(),
                    dispatcher.getBlockModel(state),
                    state,
                    position.above(),
                    poseStack,
                    bufferSource.getBuffer(WitcheryRenderTypes.talismanPlacingHighlight(correct)),
                    false,
                    TALISMAN_RANDOM,
                    TALISMAN_RANDOM.nextLong(),
                    OverlayTexture.NO_OVERLAY,
                )

                poseStack.popPose()
            }

            poseStack.popPose()
        }
    }

    @SubscribeEvent
    fun onRenderHand(event: RenderHandEvent) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player!!
        val poseStack = event.poseStack
        val hand = event.hand

        val arm = if (hand == InteractionHand.MAIN_HAND) {
            player.mainArm
        } else {
            player.mainArm.opposite
        }

        val creatureType = WitcheryDataExtensions.playerForm[player].getOrNull() ?: return

        val renderer = PlayerFormRenderingRegistry[creatureType]

        if (!renderer.shouldRenderArm()) {
            event.isCanceled = true
            return
        }

        if (hand == InteractionHand.OFF_HAND) {
            if (!renderer.shouldRenderItems(InteractionHand.OFF_HAND)) {
                event.isCanceled = true
            }

            return
        }

        val renderItems = renderer.shouldRenderItems(InteractionHand.MAIN_HAND)

        if (!player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty && renderItems) {
            return
        }

        val equipProgress = if (renderItems) {
            event.equipProgress
        } else {
            0f
        }

        val attackAnim = event.swingProgress
        val partialTick = event.partialTick

        poseStack.pushPose()
        val flag = arm != HumanoidArm.LEFT
        val f = if (flag) 1.0f else -1.0f
        val swingProgressRoot = Mth.sqrt(attackAnim)
        val swingOffsetX = -0.3f * Mth.sin(swingProgressRoot * Math.PI.toFloat())
        val swingOffsetY = 0.4f * Mth.sin(swingProgressRoot * (Math.PI.toFloat() * 2f))
        val swingOffsetZ = -0.4f * Mth.sin(attackAnim * Math.PI.toFloat())
        poseStack.translate(
            (f * (swingOffsetX + 0.64000005f)).toDouble(),
            (swingOffsetY + -0.6f + equipProgress * -0.6f).toDouble(),
            (swingOffsetZ + -0.71999997f).toDouble()
        )
        poseStack.mulPose(Axis.YP.rotationDegrees(f * 45.0f))
        val swingRoll = Mth.sin(attackAnim * attackAnim * Math.PI.toFloat())
        val swingYaw = Mth.sin(swingProgressRoot * Math.PI.toFloat())
        poseStack.mulPose(Axis.YP.rotationDegrees(f * swingYaw * 70.0f))
        poseStack.mulPose(Axis.ZN.rotationDegrees(f * swingRoll * 20.0f))
        poseStack.translate((f * -1.0f).toDouble(), 3.6, 3.5)
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * 120.0f))
        poseStack.mulPose(Axis.XP.rotationDegrees(200.0f))
        poseStack.mulPose(Axis.YN.rotationDegrees(f * 135.0f))
        poseStack.translate((f * 5.6f).toDouble(), 0.0, 0.0)
        RenderSystem.disableCull()

        val gameRenderer: EntityRenderer<*> = Minecraft.getInstance().entityRenderDispatcher.getRenderer(player)

        renderer.renderArm(
            player,
            gameRenderer as PlayerRenderer,
            poseStack,
            event.multiBufferSource,
            arm,
            equipProgress,
            attackAnim,
            event.packedLight,
            partialTick,
        )

        RenderSystem.enableCull()
        poseStack.popPose()
        event.isCanceled = true
    }

    @SubscribeEvent
    fun onBlockColorsInit(event: RegisterColorHandlersEvent.Block) {
        event.register(BlockColor { _, world, pos, _ ->
            if (world != null && pos != null) BiomeColors.getAverageFoliageColor(world, pos) else 0x48B518
        }, WitcheryWoodTypes.ROWAN.leaves)
        event.register(BlockColor { _, _, _, _ -> 0x399933 }, WitcheryWoodTypes.ALDER.leaves)
        // event.register((state, world, pos, tintIndex) -> 0xFF0022, WitcheryBlocks.TORMENT_PORTAL);
        event.register(BlockColor { _, world, pos, _ ->
            if (world != null && pos != null) {
                val kettle = WitcheryTileEntities.KETTLE.getBlockEntity(world, pos)
                if (kettle != null) {
                    return@BlockColor kettle.color
                }
            }
            -1
        }, WitcheryBlocks.KETTLE)
        event.register(
            BlockColor { _: BlockState?, _: BlockAndTintGetter?, _: BlockPos?, _: Int -> FoliageColor.getBirchColor() },
            WitcheryBlocks.SPANISH_MOSS
        )
        event.register(
            BlockColor { _: BlockState?, world: BlockAndTintGetter?, pos: BlockPos?, _: Int -> if (world != null && pos != null) 0x208030 else 0x71C35C },
            WitcheryBlocks.LEAPING_LILY
        )
        event.register({ _, _, _, _ -> 0x8D27A8 }, WitcheryBlocks.GLYPH_OTHERWHERE)
        event.register({ _, _, _, _ -> 0x992800 }, WitcheryBlocks.GLYPH_INFERNAL)
    }

    @SubscribeEvent
    fun onTickStart(event: ClientTickEvent.Pre) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return

        if (player.onGround() && minecraft.options.keyJump.isDown) {
            if (player.level().getBlockState(player.blockPosition().below()).block === WitcheryBlocks.LEAPING_LILY) {
                player.playSound(SoundEvents.ARROW_HIT, 1.0f, player.randomPitch)
            }
        }
    }

    @SubscribeEvent
    fun onItemColorsInit(event: RegisterColorHandlersEvent.Item) {
        event.register(
            ItemColor { _, tintIndex -> if (tintIndex == 0) DyeColor.BROWN.textureDiffuseColor else -1 },
            WitcheryIngredientItems.BROOM,
        )
        event.register(ItemColor { stack, tintIndex ->
            if (tintIndex == 0) WitcheryIngredientItems.ENCHANTED_BROOM.getColor(stack).textureDiffuseColor else -1
        }, WitcheryIngredientItems.ENCHANTED_BROOM)
        event.register(ItemColor { _, _ -> 7455580 }, WitcheryBlocks.LEAPING_LILY)
        event.register(
            { stack, tintIndex ->
                if (tintIndex == 0) {
                    IClientItemExtensions.of(stack).getDefaultDyeColor(stack)
                } else {
                    -1
                }
            },
            WitcheryEquipmentItems.WITCH_HAT,
            WitcheryEquipmentItems.WITCH_ROBES,
            WitcheryEquipmentItems.icySlippers,
        )
        event.register(
            { stack, tintIndex ->
                val block = (stack.item as BlockItem).block
                event.blockColors.getColor(block.defaultBlockState(), null, null, tintIndex)
            },
            WitcheryWoodTypes.ROWAN.leaves,
            WitcheryWoodTypes.ALDER.leaves,
            WitcheryWoodTypes.HAWTHORN.leaves,
            WitcheryBlocks.SPANISH_MOSS,
            WitcheryBlocks.LEAPING_LILY,
        )

        event.register(
            { stack, _ ->
                forcedItemColors.getOrDefault(stack, -1)
            },
            WitcheryIngredientItems.QUARTZ_SPHERE,
        )

        event.register({ stack, _ ->
            forcedItemColors.getOrDefault(stack, -1)
        }, Items.SNOWBALL)
    }

    @SubscribeEvent
    fun onTickEnd(event: ClientTickEvent.Post) {
        handleFormShaders()
    }

    @SubscribeEvent
    fun shouldPlaySound(event: PlayLevelSoundEvent.AtEntity) {
        if (event.source == SoundSource.MUSIC) {
            return
        }
        val player: Player? = Minecraft.getInstance().player
        if (player != null && isHelmWorn(player)) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun shouldPlaySound(event: PlaySoundEvent) {
        if (event.sound == null || event.sound!!.source == SoundSource.MUSIC) {
            return
        }

        val player: Player? = Minecraft.getInstance().player
        if (player != null && isHelmWorn(player)) {
            event.sound = null
        }
    }

    @SubscribeEvent
    fun onPlayerPreRender(event: RenderPlayerEvent.Pre) {
        val renderer = event.renderer
        val poseStack = event.poseStack
        val player = event.entity
        val packedLight = event.packedLight
        val buffer = event.multiBufferSource

        val playerForm = WitcheryDataExtensions.playerForm[player].getOrNull()
        if (playerForm != null) {
            val gui = event.partialTick == 1.0f &&
                    player.yHeadRot == player.yRot &&
                    player.yHeadRotO == player.yRot &&
                    Minecraft.getInstance().screen != null &&
                    packedLight == LightTexture.FULL_BRIGHT

            val partialTicks = event.partialTick
            val formRenderer = PlayerFormRenderingRegistry[playerForm]
            formRenderer.render(
                (player as AbstractClientPlayer),
                renderer,
                poseStack,
                partialTicks,
                packedLight,
                buffer,
                gui,
                false,
            )
            event.isCanceled = true
        }
    }

    @SubscribeEvent
    fun onClientChat(event: ClientChatEvent) {
        val message = event.originalMessage.sanitizeChant()

        for ((key, chant) in Chant.REGISTRY.entrySet()) {
            if (!chantMatches(key.location(), message)) {
                continue
            }

            if (!chant.canExecute(Minecraft.getInstance().player!!)) {
                return
            }

            event.isCanceled = true
            sendToServer(PacketChant(chant))

            return
        }
    }

    @SubscribeEvent
    fun registerClientEvents(event: RegisterClientCommandsEvent) {
        event.dispatcher.register(
            Commands.literal("chant")
                .then(Commands.argument("Chant", ChantArgumentType).executes { context ->
                    val chant = context.getArgument("Chant", Chant::class.java)

                    sendToServer(PacketChant(chant))

                    return@executes 0
                })
        )
    }

    @SubscribeEvent
    fun addTooltips(event: ItemTooltipEvent) {
        val effect = event.itemStack.get(WitcheryComponents.effectBinding) ?: return

        event.toolTip.add(1, translationComponent(TrappedPlants.DESCRIPTION_ID, effect.name))
    }

    @SubscribeEvent
    fun tagsUpdated(event: TagsUpdatedEvent) {
        if (event.updateCause == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED) {
            GuiCircleMagicBook.reload(event.registryAccess)
        }
    }

    @SubscribeEvent
    fun getEffectTooltip(event: GatherEffectScreenTooltipsEvent) {
        if (!event.effectInstance.`is`(WitcheryMobEffects.insanity)) {
            return
        }

        val minecraft = Minecraft.getInstance()
        val player = minecraft.player!!
        val tickrate = minecraft.level!!.tickRateManager().tickrate()
        val effectId = PotionInsanity.getInsanityEffectId(player, tickrate)

        event.tooltip[0] = PotionInsanity.insanityDescriptionId(effectId).asTranslated
        event.tooltip[1] = StringUtil.formatTickDuration(
            PotionInsanity.fakeInsanityDuration(player, tickrate),
            1f,
        ).asTranslated
    }
}
