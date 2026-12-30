package net.msrandom.witchery.werewolves

import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.Difficulty
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.SpawnPlacementTypes
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.levelgen.Heightmap
import net.msrandom.kotlinutils.features.ConfigurableFeatureManager
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.integration.IntegrationManager
import net.msrandom.witchery.network.WitcheryNetworkChannel.registerServerboundMessage
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.util.globalRegistryAccess
import net.msrandom.witchery.werewolves.block.ApplyWolfHeadProperties
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import net.msrandom.witchery.werewolves.block.entity.TransformationTileEntities
import net.msrandom.witchery.werewolves.brewing.action.effect.HarmWerewolvesBrewEffect
import net.msrandom.witchery.werewolves.client.TransformationSounds
import net.msrandom.witchery.werewolves.entity.EntityWolfman
import net.msrandom.witchery.werewolves.entity.WerewolfVillagerSubPredicate
import net.msrandom.witchery.werewolves.entity.WerewolvesEntities
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import net.msrandom.witchery.werewolves.integration.TransformationWitcheryIntegration
import net.msrandom.witchery.werewolves.item.WerewolvesItems
import net.msrandom.witchery.werewolves.rite.effect.TransformationRiteSerializers
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent

@Mod(WitcheryWerewolves.MOD_ID)
class WitcheryWerewolves(bus: IEventBus) {
    init {
        entitySubpredicate.register("werewolf_villager", WerewolfVillagerSubPredicate::CODEC)

        ContentRegistrar(Registries.LOOT_FUNCTION_TYPE, MOD_ID).apply {
            register("set_wolf_head_variant", ApplyWolfHeadProperties::TYPE)

            initialize(bus)
        }

        arrayOf(
            WerewolvesPlayerTraits,
            WerewolvesBlocks,
            WerewolvesEntities,
            WerewolvesEntities.spawnEggRegistrar,
            TransformationTileEntities,
            TransformationSounds,
            TransformationRiteSerializers,
            WerewolvesDataExtensions,
            WerewolvesItems,
            PlayerWerewolfInventory,
            WerewolvesAttributes,
            mobEffectRegistrar,
            dataComponentRegistrar,
            entitySubpredicate,
        ).forEach { it.initialize(bus) }

        NeoForge.EVENT_BUS.register(CommonEvents)
        IntegrationManager.register(null, /*::HuntersIntegration, */::TransformationWitcheryIntegration)

        ConfigurableFeatureManager.register(WOLF_ARMOR_ENCHANTS, false, WerewolvesConfig::enchantableWolfArmor)

        /* TODO (hunters)
        ItemCrossbowPistol.PICK_BOLT_EVENT.subscribe { entity, args ->
            if (entity in TRANSFORMED_LYCANTHROPE) {
                args.bolt = WitcheryBoltItems.SILVER_BOLT
            }
        }*/

        bus.addListener(RegisterPayloadHandlersEvent::class.java) {
            it.registrar("1").registerServerboundMessage(PacketHowl.TYPE, StreamCodec.unit(PacketHowl))
        }

        bus.addListener(EntityAttributeModificationEvent::class.java) {
            it.add(EntityType.PLAYER, WerewolvesAttributes.NO_WEAPON_DAMAGE_SPRINTING_BONUS)
            it.add(EntityType.PLAYER, WerewolvesAttributes.TOTAL_DAMAGE_BONUS)
            it.add(EntityType.PLAYER, WerewolvesAttributes.SMASH_DAMAGE_PER_FALLEN_BLOCK)
            it.add(EntityType.PLAYER, WerewolvesAttributes.ARMOR_EFFECTIVENESS_REDUCTION)
        }

        bus.addListener(RegisterDataMapTypesEvent::class.java) {
            it.register(EntityWolfman.WerewolfVariant.DATA_MAP)
        }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) { event ->
            if (event.tab == CREATIVE_MODE_TAB) {
                for (item in WerewolvesItems.entries) {
                    if (item != WerewolvesBlocks.wolfHead.asItem()) {
                        event.accept(item)
                        continue
                    }

                    val registryAccess = globalRegistryAccess

                    if (registryAccess == null) {
                        event.accept(item)
                        continue
                    }

                    registryAccess.registryOrThrow(Registries.WOLF_VARIANT).holders().forEach { variant ->
                        event.accept(item.defaultInstance.apply {
                            set(DataComponents.PROFILE, ApplyWolfHeadProperties.encode(variant, false))
                        })

                        event.accept(item.defaultInstance.apply {
                            set(DataComponents.PROFILE, ApplyWolfHeadProperties.encode(variant, true))
                        })
                    }
                }
            } else if (event.tabKey == CreativeModeTabs.SPAWN_EGGS) {
                for (item in WerewolvesEntities.spawnEggRegistrar.entries) {
                    event.accept(item)
                }
            }
        }

        bus.addListener(RegisterSpawnPlacementsEvent::class.java) {
            it.register(
                WerewolvesEntities.hellhound,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                { entityType, serverLevel, spawnType, pos, random ->
                    serverLevel.difficulty != Difficulty.PEACEFUL && Mob.checkMobSpawnRules(
                        entityType,
                        serverLevel,
                        spawnType,
                        pos,
                        random
                    )
                },
                RegisterSpawnPlacementsEvent.Operation.REPLACE,
            )
        }

        bus.addListener(FMLCommonSetupEvent::class.java) {
            it.enqueueWork {
                WerewolvesConfig.init()

                BlockEntityType.SKULL.validBlocks = BlockEntityType.SKULL.validBlocks + setOf(
                    WerewolvesBlocks.wolfHead,
                    WerewolvesBlocks.wallWolfHead,
                    WerewolvesBlocks.hellhoundHead,
                    WerewolvesBlocks.wallHellhoundHead,
                    WerewolvesBlocks.foxHead,
                    WerewolvesBlocks.wallFoxHead,
                )
            }
        }

        NeoForge.EVENT_BUS.register(WolfmanMaceDamage)
    }

    companion object {
        const val MODULE_ID = "werewolves"
        const val MOD_ID = WitcheryResurrected.MOD_ID + "_" + MODULE_ID

        private val mobEffectRegistrar = ContentRegistrar(Registries.MOB_EFFECT, MOD_ID)
        private val dataComponentRegistrar = ContentRegistrar(Registries.DATA_COMPONENT_TYPE, MOD_ID)
        private val entitySubpredicate = ContentRegistrar(Registries.ENTITY_SUB_PREDICATE_TYPE, MOD_ID)

        @JvmField
        val LYCANTHROPE = CreatureTrait.key(identifier("lycanthrope"))

        @JvmField
        val TRANSFORMED_LYCANTHROPE = CreatureTrait.key(identifier("transformed_lycanthrope"))

        @JvmField
        val TRANSFORMED_LYCANTHROPE_FORM_TAG: TagKey<PlayerForm> = TagKey.create(PlayerForm.REGISTRY, identifier("transformed_lycanthrope"))

        @JvmField
        val WOLF_ARMOR_ENCHANTS = identifier("enchantable_wolf_armor")

        @JvmField
        val WOLFSBANE = mobEffectRegistrar.register("wolfsbane") { WitcheryPotion(0x35F922) }

        @JvmField
        val harmWerewolves = mobEffectRegistrar.register("harm_werewolves") { HarmWerewolvesBrewEffect(0xC0C0C0) }.also {
            WitcheryBrewPotion.register(it) { it.value() }
        }

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
    }
}
