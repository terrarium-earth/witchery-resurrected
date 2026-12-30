package net.msrandom.witchery.covens

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.SpawnPlacementTypes
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.levelgen.Heightmap
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.kotlinutils.registry.RegistryRegistrar
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.config.WitcheryConfigOptions
import net.msrandom.witchery.covens.entity.CovenDataExtensions
import net.msrandom.witchery.covens.entity.CovenQuestBetrayalAction
import net.msrandom.witchery.covens.entity.CovenQuestBetrayalActions
import net.msrandom.witchery.covens.entity.CovenQuestSerializer
import net.msrandom.witchery.covens.entity.CovenWitchVariant
import net.msrandom.witchery.covens.entity.CovenWitchVariant.Companion.STREAM_CODEC
import net.msrandom.witchery.covens.entity.EntityCovenWitch
import net.msrandom.witchery.covens.entity.ai.CovenWitchAi
import net.msrandom.witchery.covens.items.ItemSeerStone
import net.msrandom.witchery.covens.rite.RiteEffectBeastialCall
import net.msrandom.witchery.covens.rite.RiteEffectRainingFrogs
import net.msrandom.witchery.entity.visibility.EntityAlwaysVisibleManager
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.effect.RiteEffectType
import net.msrandom.witchery.util.getValue
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries

@Mod(WitcheryCovens.MOD_ID)
class WitcheryCovens(bus: IEventBus) {
    init {
        CovenQuestBetrayalAction.Type.REGISTRY

        REGISTRIES.initialize(bus)

        riteStepTypeRegistrar.register("summon_coven") {
            EntityCovenWitch.SummonCovenRiteStep.codec
        }

        listOf(
            riteEffectDeserializerRegistrar,
            itemRegistrar,
            entityTypeRegistrar,
            spawnEggRegistrar,
            entityDataSerializerRegistrar,
            dataComponentRegistrar,
            riteStepTypeRegistrar,
            CovenQuestBetrayalActions,
            CovenDataExtensions,
            CovenWitchAi,
            CovenWitchAi.sensorRegistrar,
        ).forEach { it.initialize(bus) }

        CovenQuestSerializer.bootstrap(bus)

        MutablePlayerData.register(identifier("coven"), CovenMutableData)

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tab == CREATIVE_MODE_TAB) {
                for (item in itemRegistrar.entries) {
                    it.accept(item)
                }
            } else if (it.tabKey == CreativeModeTabs.SPAWN_EGGS) {
                for (item in spawnEggRegistrar.entries) {
                    it.accept(item)
                }
            }
        }

        bus.addListener(RegisterSpawnPlacementsEvent::class.java) {
            it.register(
                covenWitch,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                { entityType, serverLevel, spawnType, pos, random ->
                    Mob.checkMobSpawnRules(
                        entityType,
                        serverLevel,
                        spawnType,
                        pos,
                        random
                    ) && (WitcheryConfigOptions.covenWitchSpawnChance == 1 || random.nextInt(WitcheryConfigOptions.covenWitchSpawnChance) == 0)
                },
                RegisterSpawnPlacementsEvent.Operation.REPLACE,
            )
        }

        bus.addListener(FMLCommonSetupEvent::class.java) {
            it.enqueueWork {
                EntityAlwaysVisibleManager.addPredicate {
                    // A coven witch who is in a coven or who had their quest offer accepted by a player should always be tracked, since the player can summon them
                    it is EntityCovenWitch && (it.isTame || it.isAssignedToPlayer)
                }
            }
        }

        NeoForge.EVENT_BUS.register(CommonEvents)
    }

    companion object {
        const val MODULE_ID = "covens"
        const val MOD_ID = WitcheryResurrected.MOD_ID + "_" + MODULE_ID

        private val riteEffectDeserializerRegistrar = ContentRegistrar(RiteEffectType.REGISTRY, MOD_ID)
        private val itemRegistrar = ItemContentRegistrar(WitcheryResurrected.MOD_ID)
        private val entityTypeRegistrar = ContentRegistrar(Registries.ENTITY_TYPE, MOD_ID)
        private val spawnEggRegistrar = ItemContentRegistrar(MOD_ID)
        private val entityDataSerializerRegistrar = ContentRegistrar(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, MOD_ID)
        private val dataComponentRegistrar = ContentRegistrar(Registries.DATA_COMPONENT_TYPE, MOD_ID)
        private val riteStepTypeRegistrar = ContentRegistrar(RiteStep.REGISTRY, MOD_ID)

        @JvmField
        val REGISTRIES = RegistryRegistrar()

        @JvmStatic
        val covenWitch by WitcheryEntities.createMob(
            entityTypeRegistrar,
            spawnEggRegistrar,
            "coven_witch",
            EntityType.Builder.of(::EntityCovenWitch, MobCategory.CREATURE).sized(0.6f, 1.95f),
            0x111111 to 0x002D03,
        ) {
            Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
        }

        @JvmStatic
        val covenWitchVariantDataSerializer: EntityDataSerializer<Holder<CovenWitchVariant>> by entityDataSerializerRegistrar.register(
            "coven_witch_variant"
        ) {
            EntityDataSerializer.forValueType(STREAM_CODEC)
        }

        @JvmStatic
        val seerStone by itemRegistrar.register("seer_stone") {
            ItemSeerStone(Item.Properties().rarity(Rarity.UNCOMMON))
        }

        @JvmStatic
        val beastialCall by riteEffectDeserializerRegistrar.register("beastial_call", RiteEffectBeastialCall::TYPE)

        @JvmStatic
        val rainingFrogs by riteEffectDeserializerRegistrar.register("raining_frogs", RiteEffectRainingFrogs::TYPE)

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
    }
}
