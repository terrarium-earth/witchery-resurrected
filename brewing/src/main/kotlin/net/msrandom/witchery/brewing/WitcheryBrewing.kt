package net.msrandom.witchery.brewing

import com.mojang.serialization.Codec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.dispenser.ProjectileDispenseBehavior
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.EntityDataSerializerRegistrar.registering
import net.msrandom.kotlinutils.registry.RegistryRegistrar
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.BrewAction
import net.msrandom.witchery.brewing.actions.BrewingActionSerializers
import net.msrandom.witchery.brewing.actions.BrewingCauldronRitualTypes
import net.msrandom.witchery.brewing.actions.effects.*
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities
import net.msrandom.witchery.brewing.dispenser.BehaviourEndlessWaterDispense
import net.msrandom.witchery.brewing.dispersal.BrewingDispersals
import net.msrandom.witchery.brewing.entity.BrewingEntities
import net.msrandom.witchery.brewing.entity.LostSoul
import net.msrandom.witchery.brewing.fluid.BrewingFluids
import net.msrandom.witchery.brewing.inventory.BrewingContainers
import net.msrandom.witchery.brewing.item.BrewBagHandler
import net.msrandom.witchery.brewing.item.BrewBagSlot
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.item.ItemBrew
import net.msrandom.witchery.brewing.network.PacketBrewPrepared
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.brewing.recipe.BrewingRecipeSerializers
import net.msrandom.witchery.brewing.sound.BrewingSounds
import net.msrandom.witchery.brewing.symbol.BrewingSymbols
import net.msrandom.witchery.cauldron.HeatSource
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.network.WitcheryNetworkChannel.registerServerboundMessage
import net.msrandom.witchery.tags.LateBound.Companion.bind
import net.msrandom.witchery.util.*
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.streams.asSequence

@Mod(WitcheryBrewing.MOD_ID)
class WitcheryBrewing(bus: IEventBus) {
    init {
        DoubleJumpHandler

        attachmentTypeRegistrar.register("cauldron") { BrewingCauldronData.ATTACHMENT_TYPE }

        LostSoul.Type.REGISTRY
        REGISTRIES.initialize(bus)

        arrayOf(
            BrewingItems,
            BrewingItems.baseRegistrar,
            BrewingBlocks,
            BrewingTileEntities,
            BrewingComponents,
            BrewingEntities,
            BrewingEntities.spawnEggRegistrar,
            BrewingPotions,
            BrewingContainers,
            BrewingActionSerializers,
            BrewingCauldronRitualTypes,
            BrewingDispersals,
            BrewingEffects,
            BrewingRecipeSerializers,
            BrewingSymbols,
            BrewingSounds,
            BrewingFluids,
            BrewingFluids.fluidTypeRegistrar,
            CurseMap.attachmentTypeRegistrar,
            attachmentTypeRegistrar,
            entityDataSerializerRegistrar,
        ).forEach {
            it.initialize(bus)
        }

        // IntegrationManager.register(null, ::BrewingHwylaIntegration, ::BrewingTopIntegration)

        MutablePlayerData.register(identifier("bottling_skill"), BottlingSkillPlayerData)
        MutablePlayerData.register(identifier("throwing_skill"), ThrowingSkillPlayerData)

        bus.addListener(RegisterPayloadHandlersEvent::class.java) {
            it.registrar("1").registerServerboundMessage(PacketBrewPrepared.TYPE, PacketBrewPrepared.STREAM_CODEC)
        }

        bus.addListener(RegisterDataMapTypesEvent::class.java) {
            it.register(BrewAction.DATA_MAP)
            it.register(HeatSource.DATA_MAP)
            it.register(PulverizationBrewEffect.PULVERISED_FORM_DATA_MAP)
            it.register(IceWorldBrewEffect.ICE_FORM_DATA_MAP)
            it.register(RaisingBrewEffect.SUMMONS_DATA_MAP)
        }

        NeoForge.EVENT_BUS.addListener(DataMapsUpdatedEvent::class.java) {
            if (it.cause != DataMapsUpdatedEvent.UpdateCause.SERVER_RELOAD) {
                return@addListener
            }

            it.bind(RaisingBrewEffect.SUMMONS_DATA_MAP)
        }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tab == CREATIVE_MODE_TAB) {
                for (item in BrewingItems.baseRegistrar.entries) {
                    it.accept(item)
                }

                for (item in BrewingItems.entries) {
                    if (item is ItemBrew) {
                        continue
                    }

                    it.accept(item)
                }
            } else if (it.tabKey == CreativeModeTabs.SPAWN_EGGS) {
                for (item in BrewingEntities.spawnEggRegistrar.entries) {
                    it.accept(item)
                }
            }
        }

        NeoForge.EVENT_BUS.addListener(AbstractTileEntityWitchCauldron.CheckCanAddItemEvent::class.java) {
            val data = it.cauldron.getData(BrewingCauldronData.ATTACHMENT_TYPE)

            if (data.mayPlace(it.stack)) {
                it.allow()
            }
        }

        NeoForge.EVENT_BUS.addListener(AbstractTileEntityWitchCauldron.ClearCauldronEvent::class.java) {
            it.cauldron.removeData(BrewingCauldronData.ATTACHMENT_TYPE)
            it.cauldron.getData(BrewingCauldronData.ATTACHMENT_TYPE)
        }

        NeoForge.EVENT_BUS.addListener(AbstractTileEntityWitchCauldron.CauldronLoadedEvent::class.java) {
            it.cauldron.getData(BrewingCauldronData.ATTACHMENT_TYPE)
        }

        NeoForge.EVENT_BUS.addListener(AbstractTileEntityWitchCauldron.NewItemAddedEvent::class.java) {
            if (!it.cauldron.getData(BrewingCauldronData.ATTACHMENT_TYPE).handleNewItem(it.stack, it.entity)) {
                it.isCanceled = true
            }
        }

        bus.addListener(FMLCommonSetupEvent::class.java) {
            it.enqueueWork {
                WitcheryResurrected.registerDispenserBehavior(
                    BrewingItems.splashBrew,
                    ProjectileDispenseBehavior(BrewingItems.splashBrew)
                )
                WitcheryResurrected.registerDispenserBehavior(
                    BrewingItems.lingeringBrew,
                    ProjectileDispenseBehavior(BrewingItems.lingeringBrew)
                )

                WitcheryResurrected.registerDispenserBehavior(
                    BrewingItems.endlessWaterBrew,
                    BehaviourEndlessWaterDispense(),
                )

                val frogsTongueBrew = object : WitcheryBrewPotion {
                    override val effect: MobEffect
                        get() = WitcheryMobEffects.frogsTongue.value()

                    override fun affectBlock(
                        source: Entity?,
                        thrower: Entity?,
                        playerThrown: Boolean,
                        permissionEntity: Entity?,
                        world: Level,
                        position: BlockPos,
                        side: Direction,
                        radius: Int,
                        amplifier: Int,
                        effectScale: Double,
                        strengthModifier: Int
                    ) {
                        val impactLocation = if (source !== thrower) {
                            source?.position() ?: thrower?.position() ?: Vec3.atBottomCenterOf(position)
                        } else {
                            Vec3.atBottomCenterOf(position)
                        }
                        val bb = AABB(impactLocation.x - radius, impactLocation.y - radius, impactLocation.z - radius, impactLocation.x + radius, impactLocation.y + radius, impactLocation.z + radius)
                        val list1 = world.getEntitiesOfClass(Entity::class.java, bb)
                        for (targetEntity in list1) {
                            if (targetEntity !is LivingEntity) {
                                val distanceSq = targetEntity.distanceToSqr(impactLocation.x, impactLocation.y, impactLocation.z)
                                if (distanceSq > radius * radius) {
                                    continue
                                }
                                if (amplifier > 0 && thrower != null) {
                                    targetEntity.pushTowards(thrower.position(), 0.05, 0.0)
                                } else {
                                    targetEntity.pushTowards(impactLocation, 0.05, 0.0)
                                }
                            }
                        }
                    }
                }

                WitcheryBrewPotion.register(WitcheryMobEffects.frogsTongue) { frogsTongueBrew }
            }
        }

        NeoForge.EVENT_BUS.register(PotionEvents)
    }

    companion object {
        const val MODULE_ID = "brewing"

        const val MOD_ID = "witchery_" + MODULE_ID

        private val attachmentTypeRegistrar = ContentRegistrar(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID)
        private val entityDataSerializerRegistrar = ContentRegistrar(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, MOD_ID)

        @JvmField
        val REGISTRIES = RegistryRegistrar()

        @JvmField
        val FAMILIAR_GRANTS_TRIGGERED_DISPERSAL_ITEM_CURSE_MASTERY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, identifier("familiar_power/triggered_dispersal_item_curse_mastery"))

        @JvmField
        val FAMILIAR_GRANTS_CAULDRON_BREW_MASTERY: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, identifier("familiar_power/cauldron_brew_mastery"))

        @JvmField
        val FAMILIAR_GRANTS_AMPLIFIED_FROGS_LEG: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, identifier("familiar_power/amplified_frogs_leg"))

        @JvmField
        val BOTTLING_SKILL = extensionType<Player, Int>("bottling_skill", 0, intClampingCodec(0, 100), ByteBufCodecs.VAR_INT)

        @JvmField
        val THROWING_SKILL = extensionType<Player, Int>("throwing_skill", 0, intClampingCodec(0, 100), ByteBufCodecs.VAR_INT)

        @JvmField
        val STICKY_ITEMS_INVENTORY = extensionType<Player, ItemContainerContents>("sticky_items_contents", ItemContainerContents.EMPTY, ItemContainerContents.CODEC)

        // TODO Client dictated
        @JvmField
        val PREPARED_BAG_BREW = extensionType<Player, Optional<BrewBagSlot>>("prepared_bag_brew", Optional.empty())

        @JvmField
        val PERMANENT_EFFECTS = extensionType<Player, List<MobEffectInstance>>("permanent_effects", emptyList(), MobEffectInstance.CODEC.listOf())

        @JvmField
        val CURRENT_TICK_INTERACTIONS = attachmentTypeRegistrar.register("currrent_tick_interactions") {
            AttachmentType.builder { -> hashMapOf<BlockPos, Player>() }.build()
        }

        @JvmStatic
        val lostSoulType: EntityDataSerializer<Holder<LostSoul.Type>> by entityDataSerializerRegistrar.registering(LostSoul.Type.STREAM_CODEC)

        @JvmStatic
        var brewBagHandler = object : BrewBagHandler {
            override fun draw() = clientError()
            override fun reset() = clientError()

            private fun clientError(): Nothing = throw NotImplementedError("Client-only function")
        }

        fun Player.increaseBottlingSkill(current: Int = BOTTLING_SKILL[this]) {
            val newBottlingSkill = (current + 1).coerceAtMost(100)

            BOTTLING_SKILL[this] = newBottlingSkill

            if (newBottlingSkill % 30 == 0) {
                sendOverlayMessage(("brew.${WitcheryBrewing.MOD_ID}.bottling_skill_increase").asTranslated)
            }
        }

        fun Player.increaseThrowingSkill(current: Int = THROWING_SKILL[this]) {
            val newThrowingSkill = (current + 1).coerceAtMost(100)

            THROWING_SKILL[this] = newThrowingSkill

            if (newThrowingSkill % 30 == 0) {
                sendOverlayMessage(("brew.${WitcheryBrewing.MOD_ID}.throwing_skill_increase").asTranslated);
            }
        }

        fun Player.backupInventory() {
            STICKY_ITEMS_INVENTORY[this] = ItemContainerContents.fromItems(inventory.iterator().toList())
        }

        fun Player.restoreInventoryFrom(old: Player) {
            val oldInventory = STICKY_ITEMS_INVENTORY[old]

            if (oldInventory.nonEmptyItems().any()) {
                for ((slot, item) in oldInventory.stream().asSequence().withIndex()) {
                    inventory.setItem(slot, item)
                }
            }
        }

        fun Player.prepareSlot(slot: BrewBagSlot) {
            PREPARED_BAG_BREW[this] = Optional.of(slot)
        }

        fun Player.preparedSlot() = PREPARED_BAG_BREW[this].getOrNull()

        fun Player.popPreparedSlot() = PREPARED_BAG_BREW[this].getOrNull()?.also {
            PREPARED_BAG_BREW[this] = Optional.empty()
        }

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)

        internal fun <E : Entity, T : Any> extensionType(name: String, default: T, codec: Codec<T>? = null, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>? = null) =
            ExtendedDataType<E, T>(name, attachmentTypeRegistrar, default, codec, streamCodec)
    }
}
