package net.msrandom.witchery

import com.google.common.collect.ImmutableList
import net.minecraft.core.RegistryAccess
import net.minecraft.core.dispenser.BoatDispenseItemBehavior
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.core.dispenser.ProjectileDispenseBehavior
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.DispenserBlock
import net.minecraft.world.level.block.FlowerPotBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.msrandom.events.EventArgs
import net.msrandom.events.EventHandler
import net.msrandom.events.SimpleEventHandler
import net.msrandom.events.priority.CancellableEventArgs
import net.msrandom.events.priority.PriorityEventHandler
import net.msrandom.kotlinutils.features.ConfigurableFeatureManager
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.RegistryRegistrar
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.block.BloodTrap
import net.msrandom.witchery.block.MilliBottleFluidHandler
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.block.entity.PoppetShelfData
import net.msrandom.witchery.block.entity.PowerSource
import net.msrandom.witchery.block.entity.TileEntityAltar
import net.msrandom.witchery.block.toMilliBucketFluidHandler
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.block.wood.WoodFamily
import net.msrandom.witchery.cauldron.BrewItemDataManager
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.common.AltarPowerEntry
import net.msrandom.witchery.common.CandelabraLitCandlesNumberProvider
import net.msrandom.witchery.common.Chant
import net.msrandom.witchery.common.LevelBasedNumberProvider
import net.msrandom.witchery.config.ConfigManager
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.entity.PoisonFrog
import net.msrandom.witchery.entity.ai.HawthornDoorSuperstition
import net.msrandom.witchery.entity.ai.LoveBrewVillagerHandler
import net.msrandom.witchery.entity.familiar.FamiliarInfo
import net.msrandom.witchery.entity.familiar.canBeFamiliar
import net.msrandom.witchery.entity.familiar.isFamiliar
import net.msrandom.witchery.entity.trade.TradeSet
import net.msrandom.witchery.entity.trade.VillagerTrade
import net.msrandom.witchery.entity.visibility.EntityAlwaysVisibleManager
import net.msrandom.witchery.extensions.MobMerchant
import net.msrandom.witchery.features.WitcheryFeatureFlags
import net.msrandom.witchery.init.*
import net.msrandom.witchery.init.data.WitcheryEntitySubPredicates
import net.msrandom.witchery.init.data.recipes.WitcheryCraftingRecipeSerializers
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.data.rites.*
import net.msrandom.witchery.init.data.world.WitcheryStructures
import net.msrandom.witchery.init.items.*
import net.msrandom.witchery.integration.IntegrationManager
import net.msrandom.witchery.item.ItemMutandis
import net.msrandom.witchery.item.brews.ItemKettleBrew
import net.msrandom.witchery.menu.WitcheryMenuTypes
import net.msrandom.witchery.network.WitcheryNetworkChannel
import net.msrandom.witchery.resources.AltarArtifact
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.sacrifice.EntityRiteSacrifice
import net.msrandom.witchery.rite.sacrifice.ItemRiteSacrifice
import net.msrandom.witchery.rite.sacrifice.PowerRiteSacrifice
import net.msrandom.witchery.rite.sacrifice.RiteSacrifice.SacrificeType
import net.msrandom.witchery.ritual.SmallRitual
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.LateBound.Companion.bind
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.world.EntityChunkLoader
import net.msrandom.witchery.world.gen.feature.WitcheryTrunkPlacerTypes
import net.msrandom.witchery.world.gen.structure.TemplatePoolModificationRule
import net.msrandom.witchery.world.loot.NestedLootTablePool
import net.msrandom.witchery.world.loot.conditions.HasLocationBindingCondition
import net.msrandom.witchery.world.loot.functions.LevelledRandomEnchantment
import net.msrandom.witchery.world.loot.functions.SetItemGameProfile
import net.msrandom.witchery.world.loot.functions.SetTradeCostFunction
import net.msrandom.witchery.world.loot.functions.SpecificEnchantmentLevelProvider
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent
import net.neoforged.neoforge.items.wrapper.InvWrapper
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent

@JvmField
val REGISTRIES = RegistryRegistrar()

@Mod(WitcheryResurrected.MOD_ID)
class WitcheryResurrected(bus: IEventBus) {
    init {
        ContentRegistrar(Registries.LOOT_CONDITION_TYPE, MOD_ID).apply {
            register("has_location_binding", HasLocationBindingCondition::TYPE)

            initialize(bus)
        }

        ContentRegistrar(Registries.LOOT_FUNCTION_TYPE, MOD_ID).apply {
            register("levelled_random_enchantment", LevelledRandomEnchantment::TYPE)
            register("set_profile", SetItemGameProfile::TYPE)
            register("set_trade_cost", SetTradeCostFunction::TYPE)

            initialize(bus)
        }

        ContentRegistrar(Registries.LOOT_POOL_ENTRY_TYPE, MOD_ID).apply {
            register("loot_table_pool", NestedLootTablePool::TYPE)

            initialize(bus)
        }

        ContentRegistrar(Registries.CREATIVE_MODE_TAB, MOD_ID).apply {
            register("main", ::CREATIVE_MODE_TAB)

            initialize(bus)
        }

        ContentRegistrar(Registries.LOOT_NUMBER_PROVIDER_TYPE, MOD_ID).apply {
            register("enchantment_level", SpecificEnchantmentLevelProvider::TYPE)
            register("candelabra_lit_candles", CandelabraLitCandlesNumberProvider::TYPE)
            register("level_based", LevelBasedNumberProvider::TYPE)

            initialize(bus)
        }

        ConfigurableFeatureManager.register(WitcheryFeatureFlags.STATUE_OF_THE_GODDESS_RECIPE, false, WitcheryConfigOptions::allowGoddessStatueRecipe)
        ConfigurableFeatureManager.register(WitcheryFeatureFlags.VOID_BRAMBLE_RECIPE, false, WitcheryConfigOptions::allowVoidBrambleRecipe)
        ConfigurableFeatureManager.register(WitcheryFeatureFlags.ENCHANTED_GOLDEN_APPLE_INFUSION_RITE, true, WitcheryConfigOptions::allowEnchantedGoldenAppleInfusionRite)

        bus.register(ConfigurableFeatureManager)

        // TODO This is not really preferable to manually adding these to the NewRegistryEvent, since we have to class load most anyways and it's just harder to tell what does and doesn't need to be here
        Chant.REGISTRY
        PlayerForm.REGISTRY
        Rite.REGISTRY
        CreatureTrait.REGISTRY
        AltarArtifact::class
        ItemMutandis.MutandisPlantMutation.DATA_MAP
        TradeSet.REGISTRY
        VillagerTrade.REGISTRY

        REGISTRIES.initialize(bus)

        bus.addListener(RegisterDataMapTypesEvent::class.java) {
            it.register(AltarArtifact.ITEM_DATA_MAP)
            it.register(AltarArtifact.BLOCK_DATA_MAP)

            it.register(AltarPowerEntry.DATA_MAP)

            it.register(ItemMutandis.MutandisPlantMutation.DATA_MAP)

            it.register(FamiliarInfo.DATA_MAP)

            it.register(PlayerTrait.STATS_DATA_MAP)
            it.register(PlayerForm.STATS_DATA_MAP)

            it.register(BrewItemDataManager.BrewItemData.DATA_MAP)

            it.register(CreatureTrait.PREDICATES)

            it.register(TemplatePoolModificationRule.DATA_MAP)

            it.register(MobMerchant.MobMerchantInfo.DATA_MAP)
        }

        NeoForge.EVENT_BUS.addListener(DataMapsUpdatedEvent::class.java) {
            if (it.cause != DataMapsUpdatedEvent.UpdateCause.SERVER_RELOAD) {
                return@addListener
            }

            it.bind(CreatureTrait.PREDICATES)
            it.bind(ItemMutandis.MutandisPlantMutation.DATA_MAP)
            it.bind(MobMerchant.MobMerchantInfo.DATA_MAP)
            it.bind(BrewItemDataManager.BrewItemData.DATA_MAP)
        }

        ITEM_REGISTERS.forEach { it.initialize(bus) }

        arrayOf(
            WitcheryBlocks,
            WitcheryComponents,
            WitcheryMobEffects,
            WitcherySounds,
            WitcheryEntities,
            WitcheryEntities.spawnEggRegistrar,
            WitcheryEntityAttributes,
            WitcheryTileEntities,
            WitcheryMenuTypes,
            WitcheryCraftingRecipeSerializers,
            WitcheryCustomRecipeTypes,
            WitcherySpellEffects,
            WitcheryParticles,
            WitcheryCustomRecipeTypes.serializerRegistrar,
            WitcheryCurses,
            WitcheryDataExtensions,
            TrappedPlants.attachmentRegistrar,
            WitcherySummonedItemActions,
            WitcheryRiteActions,
            WitcheryItemReturnSerializers,
            WitcheryRiteEffectTypes,
            WitcheryRiteRequirements,
            WitcheryPointsOfInterest,
            WitcheryTrunkPlacerTypes,
            WitcheryCauldronRitualTypes,
            WitcheryStructures.structureTypeRegistrar,
            WitcheryStructures.structurePieceRegistrar,
            WitcheryStructures.structureProcessorRegistrar,
            HawthornDoorSuperstition.memoryModuleRegistrar,
            CauldronRitualStatus.Failure.REGISTRAR,
            WitcheryEntitySubPredicates,
            WitcheryArmorMaterials,
            PoppetShelfData,
            PoisonFrog,
            LoveBrewVillagerHandler.activityRegistrar,
            WitcheryGameEvents,
        ).forEach { it.initialize(bus) }

        // TODO Do more small bootstrap methods
        SmallRitual.bootstrap(bus)
        WitcheryWoodTypes.bootstrap(bus)
        RiteStep.bootstrap(bus)

        ContentRegistrar(SacrificeType.REGISTRY, WitcheryResurrected.MOD_ID).apply {
            register("item") { ItemRiteSacrifice.Type }
            register("entity") { EntityRiteSacrifice.Type }
            register("power") { PowerRiteSacrifice.Type }
        }.initialize(bus)

        bus.addListener(RegisterPayloadHandlersEvent::class.java) {
            WitcheryNetworkChannel.init(it.registrar("1"))
        }

        bus.addListener(EntityAttributeCreationEvent::class.java) {
            for ((type, attributes) in WitcheryEntities.ENTITY_ATTRIBUTES) {
                it.put(type.get(), attributes.get().build())
            }
        }

        bus.addListener(EntityAttributeModificationEvent::class.java) {
            it.add(EntityType.PLAYER, WitcheryEntityAttributes.extraJumpVelocity)
            it.add(EntityType.PLAYER, WitcheryEntityAttributes.leapVelocity)
            it.add(EntityType.PLAYER, WitcheryEntityAttributes.hurtDamageReduction)
            it.add(EntityType.PLAYER, WitcheryEntityAttributes.damageCap)
        }

        bus.addListener(RegisterTicketControllersEvent::class.java) {
            it.register(EntityChunkLoader.controller)
        }

        WoodFamily.REGISTRY

        MutablePlayerData.registerDefaults()
        registerIntegrations()

        bus.addListener(FMLCommonSetupEvent::class.java) {
            it.enqueueWork {
                registerDispenserBehaviors()

                WitcheryConfigOptions.update()

                IntegrationManager.init()

                for (woodType in WitcheryWoodType.KEY_MAPPER.values) {
                    val saplingKey = BuiltInRegistries.ITEM.getNonDefaultedKey(woodType.sapling.asItem())

                    (Blocks.FLOWER_POT as FlowerPotBlock).addPlant(saplingKey, woodType::pottedSapling)

                    BlockEntityType.SIGN.validBlocks = BlockEntityType.SIGN.validBlocks + setOf(woodType.sign, woodType.wallSign)
                    BlockEntityType.HANGING_SIGN.validBlocks = BlockEntityType.HANGING_SIGN.validBlocks + setOf(woodType.sign, woodType.wallHangingSign)
                }

                val superstitionMemories = sequenceOf(
                    HawthornDoorSuperstition.hawthornDoorToAvoid,
                    HawthornDoorSuperstition.walkTargetHawthornDoor,
                )

                Villager.MEMORY_TYPES = ImmutableList.copyOf((Villager.MEMORY_TYPES.asSequence() + superstitionMemories).iterator())

                EntityAlwaysVisibleManager.addPredicate {
                    it.canBeFamiliar && it.isFamiliar
                }
            }
        }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tabKey == CreativeModeTabs.SPAWN_EGGS) {
                for (item in WitcheryEntities.spawnEggRegistrar.entries) {
                    it.accept(item.defaultInstance)
                }
            }
        }

        bus.addListener(RegisterCapabilitiesEvent::class.java) {
            it.registerBlockEntity(BloodTrap.CAPABILITY, WitcheryTileEntities.bloodTrap) { trap, _ ->
                trap.bloodTrapHandler
            }

            it.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WitcheryTileEntities.KETTLE) { entity, _ ->
                toMilliBucketFluidHandler(entity.tank)
            }

            it.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WitcheryTileEntities.fluidCauldron) { entity, _ ->
                toMilliBucketFluidHandler(entity.tank)
            }

            it.registerBlockEntity(MilliBottleFluidHandler.CAPABILITY, WitcheryTileEntities.KETTLE) { entity, _ ->
                entity.tank
            }

            it.registerBlockEntity(
                MilliBottleFluidHandler.CAPABILITY,
                WitcheryTileEntities.fluidCauldron
            ) { entity, _ ->
                entity.tank
            }

            it.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WitcheryTileEntities.KETTLE, ::SidedInvWrapper)
            it.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WitcheryTileEntities.WITCHES_OVEN, ::SidedInvWrapper)
            it.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WitcheryTileEntities.DISTILLERY, ::SidedInvWrapper)

            it.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WitcheryTileEntities.POPPET_SHELF) { entity, _ ->
                InvWrapper(entity)
            }

            it.registerBlock(
                PowerSource.CAPABILITY,
                { _, pos, _, _, _ -> PowerSource.CreativeSource(pos) },
                WitcheryBlocks.creativeAltar
            )

            it.registerBlockEntity(PowerSource.CAPABILITY, WitcheryTileEntities.ALTAR) { entity, _ -> entity }

            it.registerItem(TrappedPlants.TrappedPlant.CAPABILITY, { stack, _ ->
                stack.item as TrappedPlants.TrappedPlant
            }, *WitcheryBrewItems.mineEffects.toTypedArray())
        }

        NeoForge.EVENT_BUS.register(ForgeCommonEvents)
        NeoForge.EVENT_BUS.register(PoisonFrog)
        NeoForge.EVENT_BUS.register(LoveBrewVillagerHandler)
    }

    companion object {
        const val MOD_ID = "witchery"

        @JvmField
        val ROOT_CONFIG_MODULE = ConfigManager[MOD_ID]

        @JvmField
        val BLACK_MAGIC_PERFORMED_EVENT: EventHandler<Player, EventArgs> = SimpleEventHandler()

        @JvmField
        val CHECK_MAGICAL_PROTECTION_EVENT: EventHandler<LivingEntity, CheckMagicalImmunityEventArgs> =
            SimpleEventHandler()

        @JvmField
        val CHECK_CAN_USE_MAGIC_EVENT: EventHandler<LivingEntity, CheckCanUseMagicEventArgs> = SimpleEventHandler()

        @JvmField
        val REMOVE_ARMOR_EVENT: PriorityEventHandler<LivingEntity, CancellableEventArgs> =
            PriorityEventHandler<LivingEntity, CancellableEventArgs>()

        @JvmField
        val ITEM_REGISTERS = listOf(
            WitcheryFumeItems,
            WitcheryBrewItems,
            WitcheryBookItems,
            WitcheryIngredientItems,
            WitcheryPoppetItems,
            WitcheryGeneralItems,
            WitcheryEquipmentItems,
        )

        @JvmStatic
        val LivingEntity.isProtectedFromMagic: Boolean
            get() {
                val args = CheckMagicalImmunityEventArgs()
                CHECK_MAGICAL_PROTECTION_EVENT.accept(this, args)

                return args.isImmune
            }

        @JvmStatic
        val LivingEntity.canUseMagic: Boolean
            get() {
                val args = CheckCanUseMagicEventArgs()
                CHECK_CAN_USE_MAGIC_EVENT.accept(this, args)

                return args.canUseMagic
            }

        @JvmStatic
        lateinit var instance: WitcheryResurrected

        lateinit var clientLevelEntityListAccessor: Level.() -> Iterable<Entity> // Used to access client entity list in a common safe manner
        lateinit var clientRegistryAccess: (() -> RegistryAccess?)
        lateinit var openAltarScreen: TileEntityAltar.() -> Unit
        lateinit var openBookScreen: (stack: ItemStack, hand: InteractionHand) -> Unit
        lateinit var openMedallionScreen: (hand: InteractionHand) -> Unit

        private fun registerIntegrations() {
            /*            register(
                        CONFIG_MODULE,
                        ::BloodMagicIntegration,
                        ::HwylaIntegration,
                        ::TopIntegration,
                        ::MorphIntegration,
                        ::BaublesIntegration
                        ::ThaumcraftIntegration
                    )*/
        }

        private fun registerDispenserBehaviors() {
            for (item in WitcheryBrewItems.entries) {
                if (item is ItemKettleBrew && item.isPotion) {
                    registerDispenserBehavior(
                        item,
                        ProjectileDispenseBehavior(item),
                    )
                }
            }

            registerDispenserBehavior(
                WitcheryWoodTypes.ROWAN.boat,
                BoatDispenseItemBehavior(WitcheryWoodTypes.ROWAN.boatType),
            )

            registerDispenserBehavior(
                WitcheryWoodTypes.ALDER.boat,
                BoatDispenseItemBehavior(WitcheryWoodTypes.ALDER.boatType),
            )

            registerDispenserBehavior(
                WitcheryWoodTypes.HAWTHORN.boat,
                BoatDispenseItemBehavior(WitcheryWoodTypes.HAWTHORN.boatType),
            )
        }

        fun registerDispenserBehavior(item: Item, behavior: DispenseItemBehavior) =
            DispenserBlock.registerBehavior(item, behavior)

        @JvmStatic
        fun identifier(name: String): ResourceLocation =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
    }
}

class CheckMagicalImmunityEventArgs : EventArgs() {
    private var _immune = false
    val isImmune get() = _immune

    fun setImmune() {
        _immune = true
    }
}

class CheckCanUseMagicEventArgs : EventArgs() {
    private var _canUseMagic = true
    val canUseMagic get() = _canUseMagic

    fun disableMagicAbility() {
        _canUseMagic = false
    }
}

fun isModLoaded(modId: String) =
    ModList.get().isLoaded(modId)
