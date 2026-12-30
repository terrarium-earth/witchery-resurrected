package net.msrandom.witchery.vampires

import com.google.common.collect.ImmutableList
import net.minecraft.core.UUIDUtil
import net.minecraft.core.dispenser.ProjectileDispenseBehavior
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.item.CreativeModeTabs
import net.msrandom.kotlinutils.registry.ActivityRegistrar.register
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.integration.IntegrationManager
import net.msrandom.witchery.network.WitcheryNetworkChannel.registerServerboundMessage
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.vampires.block.VampireBlocks
import net.msrandom.witchery.vampires.block.entity.TransformationTileEntities
import net.msrandom.witchery.vampires.brewing.action.effect.WeakenVampiresBrewEffect
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.vampires.entity.BloodContainer
import net.msrandom.witchery.vampires.entity.VampireAttributes
import net.msrandom.witchery.vampires.entity.VampireEntities
import net.msrandom.witchery.vampires.extensions.PlayerBloodContainer
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.extensions.VillagerBloodContainer
import net.msrandom.witchery.vampires.integration.VillagesIntegration
import net.msrandom.witchery.vampires.item.UnfilledObservationsOfAnImmortalPredicate
import net.msrandom.witchery.vampires.item.VampireArmorMaterials
import net.msrandom.witchery.vampires.item.VampireComponents
import net.msrandom.witchery.vampires.item.VampireItems
import net.msrandom.witchery.vampires.network.PacketSyncImmortalObservationsBook
import net.msrandom.witchery.vampires.network.PacketTriggerSelectedVampireAbility
import net.msrandom.witchery.vampires.potion.TransformationPotions
import net.msrandom.witchery.vampires.recipe.TransformationRecipeSerializers
import net.msrandom.witchery.vampires.rite.effect.TransformationRiteSerializers
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.isVampire
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import java.util.*

@Mod(WitcheryVampires.MOD_ID)
class WitcheryVampires(bus: IEventBus) {
    init {
        ContentRegistrar(Registries.ITEM_SUB_PREDICATE_TYPE, MOD_ID).apply {
            register("unfilled_observations_of_an_immortal", UnfilledObservationsOfAnImmortalPredicate::TYPE)

            initialize(bus)
        }

        arrayOf(
            VampiresPlayerTraits,
            VampireBlocks,
            VampireEntities,
            VampireEntities.spawnEggRegistrar,
            TransformationTileEntities,
            TransformationRecipeSerializers,
            TransformationPotions,
            TransformationSounds,
            TransformationRiteSerializers,
            VampireDataExtensions,
            VampireItems,
            VampireComponents,
            VampireArmorMaterials,
            VampireAttributes,
            mobEffectRegistrar,
            activityRegistrar,
            memoryModuleTypeRegistrar,
        ).forEach {
            it.initialize(bus)
        }

        bus.addListener(RegisterPayloadHandlersEvent::class.java) {
            val registrar = it.registrar("1")

            registrar.registerServerboundMessage(PacketTriggerSelectedVampireAbility.TYPE, StreamCodec.unit(PacketTriggerSelectedVampireAbility))
            registrar.registerServerboundMessage(PacketSyncImmortalObservationsBook.TYPE, PacketSyncImmortalObservationsBook.STREAM_CODEC)
        }

        // IntegrationManager.register(null, ::HuntersIntegration)
        IntegrationManager.register(null, ::VillagesIntegration)

        NeoForge.EVENT_BUS.register(CommonEvents)

        TeleportationUtil.TELEPORTATION_EFFECTS_EVENT.subscribe { entity, args ->
            if (entity.isVampire()) {
                entity.playSound(TransformationSounds.ENTITY_VAMPIRE_POOF, 0.5f, entity.randomPitch)
                entity.level().addNewParticles(ParticleTypes.SMOKE, entity.x, entity.y, entity.z, xOffset = 0.5, yOffset = 2.0)
                args.cancel()
            }
        }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tab == CREATIVE_MODE_TAB) {
                for (item in VampireItems.entries) {
                    it.accept(item)
                }
            } else if (it.tabKey == CreativeModeTabs.SPAWN_EGGS) {
                for (item in VampireEntities.spawnEggRegistrar.entries) {
                    it.accept(item)
                }
            }
        }

        bus.addListener(FMLCommonSetupEvent::class.java) {
            it.enqueueWork {
                // TODO (villages)
                // WitcheryResurrected.apothecaryCareer.addTrade(1, Villager.ListItemForEmeralds(ItemStack(TransformationBlocks.garlic), Villager.PriceInfo(5, 5)))

                VampiresConfig.init()

                WitcheryResurrected.registerDispenserBehavior(
                    VampireItems.sunGrenade,
                    ProjectileDispenseBehavior(VampireItems.sunGrenade)
                )

                Villager.MEMORY_TYPES = ImmutableList.copyOf((Villager.MEMORY_TYPES.asSequence() + mesmerizerMemory).iterator())
            }
        }

        bus.addListener(RegisterCapabilitiesEvent::class.java) {
            it.registerEntity(BloodContainer.CAPABILITY, EntityType.PLAYER) { entity, _ ->
                PlayerBloodContainer(entity)
            }

            it.registerEntity(BloodContainer.CAPABILITY, EntityType.VILLAGER) { entity, _ ->
                VillagerBloodContainer(entity)
            }

            it.registerEntity(BloodContainer.CAPABILITY, EntityType.WANDERING_TRADER) { entity, _ ->
                VillagerBloodContainer(entity)
            }
        }

        bus.addListener(EntityAttributeModificationEvent::class.java) {
            it.add(EntityType.PLAYER, VampireAttributes.bloodPower, 0.0)
        }
    }

    companion object {
        const val MODULE_ID = "vampires"
        const val MOD_ID = WitcheryResurrected.MOD_ID + "_" + MODULE_ID

        private val activityRegistrar = ContentRegistrar(Registries.ACTIVITY, MOD_ID)
        private val memoryModuleTypeRegistrar = ContentRegistrar(Registries.MEMORY_MODULE_TYPE, MOD_ID)
        private val mobEffectRegistrar = ContentRegistrar(Registries.MOB_EFFECT, MOD_ID)

        @JvmStatic
        val mesmerizedActivity by activityRegistrar.register("mesmerized")

        @JvmStatic
        val mesmerizerMemory by memoryModuleTypeRegistrar.register("mesmerizer") {
            MemoryModuleType(Optional.of(UUIDUtil.CODEC))
        }

        @JvmStatic
        val weakenVampires = mobEffectRegistrar.register("weaken_vampires") {
            WeakenVampiresBrewEffect(0)
        }

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
    }
}
