package net.msrandom.witchery.vampires.item

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.BlockTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.Chicken
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.UseAnim
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.transformation.PlayerTrait.Companion.infect
import net.msrandom.witchery.util.*
import net.msrandom.witchery.vampires.VampiresConfig
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.vampires.entity.Elle
import net.msrandom.witchery.vampires.entity.VampireEntities.elle
import net.msrandom.witchery.vampires.extensions.bloodPower
import net.msrandom.witchery.vampires.extensions.tryDecreaseBloodPower
import net.msrandom.witchery.vampires.item.VampireItems.fullGlassGoblet
import net.msrandom.witchery.vampires.item.VampireItems.glassGoblet
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.isInSunlight
import kotlin.jvm.optionals.getOrNull

class ItemGlassGoblet(properties: Properties, private val isFull: Boolean) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        if (isFull) {
            val bloodName = ItemTaglockKit.getBoundEntityName(stack, context.level())
            if (bloodName != null) {
                tooltipComponents.add(
                    translationComponent(
                        "$descriptionId.tip",
                        bloodName.copy().withStyle(ChatFormatting.DARK_RED)
                    )
                )
            }
        }
    }

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = 32

    override fun getUseAnimation(stack: ItemStack) = if (isFull) {
        UseAnim.DRINK
    } else {
        UseAnim.BLOCK
    }

    private fun isElleNear(world: Level, pos: BlockPos) =
        world.getEntitiesOfClass(
            Elle::class.java,
            AABB(pos.x - 31.5, pos.y - 32.0, pos.z - 31.5, pos.x + 32.5, pos.y + 32.0, pos.z + 32.5)
        ).isNotEmpty()

    fun getNewGoblet(oldStack: ItemStack, entity: Entity?): ItemStack {
        return if (entity is LivingEntity) {
            ItemStack(fullGlassGoblet, oldStack.count).apply {
                set(WitcheryComponents.entityBinding, EntityBinding.from(entity))
            }
        } else {
            ItemStack(glassGoblet, oldStack.count)
        }
    }

    private fun hasChickenBlood(stack: ItemStack) = stack.get(WitcheryComponents.entityBinding)?.let {
        it is EntityBinding.Creature && it.type == EntityType.CHICKEN
    } ?: false

    override fun finishUsingItem(stack: ItemStack, world: Level, entity: LivingEntity): ItemStack {
        if (!world.isClientSide && entity is Player) {
            val vampireLevel = entity.getTraitLevel(VampiresPlayerTraits.vampirism)
            if (!isFull) {
                if (vampireLevel >= 9) {
                    if (entity.tryDecreaseBloodPower(125)) {
                        world.playSound(
                            null,
                            entity.x,
                            entity.y + entity.bbHeight * 0.85f,
                            entity.z,
                            TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK,
                            entity.soundSource,
                            0.5f,
                            world.randomPitch,
                        )
                        world.addNewParticles(
                            DustParticleOptions.REDSTONE,
                            entity.x,
                            entity.y + entity.bbHeight * 0.85f,
                            entity.z,
                            xOffset = 0.8,
                            yOffset = 0.3,
                        )
                        return getNewGoblet(stack, entity)
                    } else {
                        entity.sendOverlayMessage(
                            (glassGoblet.descriptionId + ".needs_blood").asTranslated.withStyle(
                                ChatFormatting.RED
                            )
                        )
                        entity.playSoundAt(WitcherySounds.GENERIC_FAILURE, entity.soundSource)
                    }
                } else if (vampireLevel > 0) {
                    entity.sendOverlayMessage(
                        (glassGoblet.descriptionId + ".not_master").asTranslated.withStyle(
                            ChatFormatting.RED
                        )
                    )
                    entity.playSoundAt(WitcherySounds.GENERIC_FAILURE, entity.soundSource)
                } else {
                    entity.sendOverlayMessage((glassGoblet.descriptionId + ".failed").asTranslated.withStyle(ChatFormatting.RED))
                    entity.playSoundAt(WitcherySounds.GENERIC_FAILURE, entity.soundSource)
                }
            } else {
                world.playSound(
                    null,
                    entity.blockPosition(),
                    SoundEvents.PLAYER_BURP,
                    entity.soundSource,
                    0.5f,
                    world.random.nextFloat() * 0.1f + 0.9f
                )

                if (vampireLevel == 0 && !hasChickenBlood(stack)) {
                    /*                  TODO (werewolves)
                                        if (!TransformationConfig.allowVampireWolfHybrids && playerEx.hasPlayerTrait(lycanthropy)) {
                                            entity.sendMessage(("rite." + WitcheryVampires.MOD_ID + ".wolf_curse.hybridsnotallow").asTranslated.withStyle(ChatFormatting.RED))
                                            return stack
                                        }*/

                    if (entity.bloodPower == 0) {
                        entity.infect(VampiresPlayerTraits.vampirism)
                    } else if (entity.isInSunlight()) {
                        entity.igniteForSeconds(5f)
                    } else {
                        entity.addEffect(MobEffectInstance(MobEffects.HUNGER, 600))
                        entity.addEffect(MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1))
                    }
                }
                return getNewGoblet(stack, null)
            }
        }
        return stack
    }

    private fun fail(player: Player, stack: ItemStack): InteractionResultHolder<ItemStack> {
        player.displayClientMessage((glassGoblet.descriptionId + ".something_wrong").asTranslated.withStyle(ChatFormatting.RED), true)
        player.playSoundAt(WitcherySounds.GENERIC_FAILURE, player.soundSource)
        return InteractionResultHolder(InteractionResult.FAIL, stack)
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val hit = player.getRelativeBlockHitResult(0.4)
        var stack = player.getItemInHand(hand)

        if (hit == null || hit.type != HitResult.Type.BLOCK || level.getBlockState(hit.blockPos).block !== Blocks.SKELETON_SKULL) {
            player.startUsingItem(hand)
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide)
        }

        if (!hasChickenBlood(stack)) {
            return fail(player, stack)
        }

        if (!level.dimensionTypeRegistration().value().natural()) {
            return fail(player, stack)
        }

        if (!level.canSeeSky(hit.blockPos)) {
            return fail(player, stack)
        }

        if (level.isDay) {
            return fail(player, stack)
        }

        if (!VampiresConfig.allowVampireRitual) {
            return fail(player, stack)
        }

        if (isElleNear(level, hit.blockPos.below())) {
            return fail(player, stack)
        }

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack)
        }

        if (!isRitual(level as ServerLevel, hit.blockPos)) {
            return fail(player, stack)
        }

        val newGoblet = getNewGoblet(stack, null)
        player.setItemInHand(hand, newGoblet)

        val bolt = EntityType.LIGHTNING_BOLT.create(level)!!
        bolt.moveTo(hit.blockPos.x + 0.5, hit.blockPos.y + 0.05, hit.blockPos.z + 0.5)
        bolt.setVisualOnly(true)
        level.removeBlock(hit.blockPos, false)
        level.addFreshEntity(bolt)

        val elle = elle.create(level)!!

        elle.setPersistenceRequired()
        elle.moveTo(hit.blockPos.x + 0.5, hit.blockPos.y + 1.05, hit.blockPos.z + 0.5, 0.0f, 0.0f)
        elle.ownerUUID = player.uuid
        elle.setTame(true, false)
        level.broadcastEntityEvent(elle, EntityEvent.TAMING_SUCCEEDED)

        level.playSound(
            null,
            hit.blockPos.x + 0.5,
            hit.blockPos.y + 1.05,
            hit.blockPos.z + 0.5,
            TransformationSounds.ENTITY_LILITH_AMBIENT,
            player.soundSource,
            0.5f,
            level.randomPitch,
        )

        level.addNewParticles(
            DustParticleOptions.REDSTONE,
            hit.blockPos.x + 0.5,
            hit.blockPos.y + 1.05,
            hit.blockPos.z + 0.5,
            yOffset = 2.0,
        )

        player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.start").asTranslated.withStyle(ChatFormatting.RED))

        level.addFreshEntity(elle)
        return InteractionResultHolder.consume(newGoblet)
    }

    companion object {
        private val RITUAL_STRUCTURE_ID = WitcheryVampires.identifier("lilith_ritual")
        private val START = Blocks.SKELETON_SKULL

        private data class RitualMatchContext(
            val blocks: List<StructureTemplate.StructureBlockInfo>,
            val starts: List<StructureTemplate.StructureBlockInfo>,
        ) {
            companion object {
                fun create(level: ServerLevel): RitualMatchContext? {
                    val template = level.server.structureManager[RITUAL_STRUCTURE_ID].getOrNull() ?: return null

                    val settings = StructurePlaceSettings()

                    val palette = settings.getRandomPalette(template.palettes, BlockPos.ZERO)

                    return RitualMatchContext(palette.blocks(), palette.blocks(START))
                }
            }
        }

        private fun isRitual(level: ServerLevel, pos: BlockPos): Boolean {
            val context = RitualMatchContext.create(level) ?: return false

            return isRitual(level, pos, context)
        }

        private fun isRitual(level: ServerLevel, pos: BlockPos, matchContext: RitualMatchContext): Boolean {
            if (!level.getBlockState(pos).`is`(Blocks.SKELETON_SKULL)) {
                return false
            }

            for (dx in pos.x - 3..pos.x + 3) {
                for (dz in pos.z - 3..pos.z + 3) {
                    val p = BlockPos(dx, pos.y, dz)

                    if (!level.getBlockState(p.below()).isRedstoneConductor(level, p.below())) {
                        return false
                    }

                    if (!level.isAir(p.above())) {
                        return false
                    }

                    if (!level.isAir(p.above(2))) {
                        return false
                    }
                }
            }

            for (start in matchContext.starts) {
                val offset = pos - start.pos()

                for (info in matchContext.blocks) {
                    if (info == start) {
                        continue
                    }

                    val blockPos = offset + info.pos()

                    val state = level.getBlockState(blockPos)

                    if (info.state().`is`(BlockTags.CANDLES) && state.`is`(BlockTags.CANDLES)) {
                        continue
                    }

                    if (!state.`is`(info.state().block)) {
                        return false
                    }
                }
            }

            return true
        }

        fun handleCreatureDeath(level: ServerLevel, player: Player, victim: LivingEntity) {
            if (victim !is Chicken || !player.mainHandItem.`is`(WitcheryGeneralItems.boline)) {
                return
            }

            val context = RitualMatchContext.create(level) ?: return

            for (i in -1 until Inventory.getSelectionSize()) {
                val stack = if (i == -1) {
                    player.offhandItem
                } else {
                    player.inventory.getItem(i)
                }

                if (stack.item !is ItemGlassGoblet) {
                    continue
                }

                for (dx in -1..1) {
                    for (dz in -1..1) {
                        for (dy in -1..1) {
                            if (!isRitual(level, victim.blockPosition().offset(dx, dy, dz), context)) {
                                continue
                            }

                            val filledItem = (stack.item as ItemGlassGoblet).getNewGoblet(stack, victim)

                            if (i == -1) {
                                player.setItemInHand(InteractionHand.OFF_HAND, filledItem)
                            } else {
                                player.inventory.setItem(i, filledItem)
                            }

                            level.playSound(
                                null,
                                victim.x,
                                victim.y + victim.bbHeight * 0.85f,
                                victim.z,
                                TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK, // TODO soundevent subtitle
                                player.soundSource,
                                0.5f,
                                level.randomPitch,
                            )

                            level.addNewParticles(
                                DustParticleOptions.REDSTONE,
                                victim.x,
                                victim.y + victim.bbHeight * 0.85f,
                                victim.z,
                                xOffset = 0.5,
                                yOffset = 0.5
                            )
                            return
                        }
                    }
                }

                break
            }
        }
    }
}
