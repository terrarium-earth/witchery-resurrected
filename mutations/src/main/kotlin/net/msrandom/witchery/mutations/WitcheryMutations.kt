package net.msrandom.witchery.mutations

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BlockTags
import net.minecraft.util.RandomSource
import net.minecraft.world.Difficulty
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.SpawnPlacementTypes
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.levelgen.Heightmap
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.RegistryRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.entity.TameableFlyingMob
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.mutations.block.MutationBlocks
import net.msrandom.witchery.mutations.block.entity.MutationTileEntities
import net.msrandom.witchery.mutations.effect.BrewPoisonFrogs
import net.msrandom.witchery.mutations.effect.MutationMobEffects
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.msrandom.witchery.mutations.entity.MutationsEntityDataSerializers
import net.msrandom.witchery.mutations.entity.Owl
import net.msrandom.witchery.mutations.entity.OwlBrewingDeliveryHandler
import net.msrandom.witchery.mutations.entity.TrappedInCritterSnareSubPredicate
import net.msrandom.witchery.mutations.entity.WingedMonkey
import net.msrandom.witchery.mutations.entity.ai.MutationActivities
import net.msrandom.witchery.mutations.entity.ai.MutationMemoryModules
import net.msrandom.witchery.mutations.entity.ai.MutationSensors
import net.msrandom.witchery.mutations.item.AugmentLouseContents
import net.msrandom.witchery.mutations.item.MutationComponents
import net.msrandom.witchery.mutations.item.MutationItems
import net.msrandom.witchery.mutations.sound.MutationSounds
import net.msrandom.witchery.util.getValue
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent

@Mod(WitcheryMutations.MOD_ID)
class WitcheryMutations(bus: IEventBus) {
    init {
        REGISTRIES.initialize(bus)

        entitySubPredicateTypeRegistrar.register("trapped_in_critter_snare", TrappedInCritterSnareSubPredicate::CODEC)

        Owl.Variant.REGISTRY
        WingedMonkey.Variant.REGISTRY

        arrayOf(
            MutationBlocks,
            MutationItems,
            MutationSounds,
            MutationEntities,
            MutationEntities.spawnEggRegistrar,
            MutationTileEntities,
            MutationBlockReplacements,
            MutationComponents,
            MutationsEntityDataSerializers,
            MutationMobEffects,
            MutationMobEffects.baseRegistrar,
            MutationActivities,
            MutationMemoryModules,
            MutationSensors,
            entitySubPredicateTypeRegistrar,
            recipeSerializerRegistrar,
        ).forEach {
            it.initialize(bus)
        }

        MutationPattern.REGISTRY

        bus.addListener(RegisterSpawnPlacementsEvent::class.java) {
            fun <T : TameableFlyingMob> flyingSpawnPredicate(
                entityType: EntityType<T>,
                serverLevel: ServerLevelAccessor,
                spawnType: MobSpawnType,
                pos: BlockPos,
                random: RandomSource
            ): Boolean {
                if (random.nextInt(3) == 0) {
                    return false
                }

                if (pos.y < serverLevel.seaLevel) {
                    return false
                }

                return serverLevel.getBlockState(pos.below()).`is`(BlockTags.PARROTS_SPAWNABLE_ON)
            }

            it.register(
                MutationEntities.owl,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING,
                ::flyingSpawnPredicate,
                RegisterSpawnPlacementsEvent.Operation.REPLACE,
            )

            it.register(
                MutationEntities.wingedMonkey,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING,
                ::flyingSpawnPredicate,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
            )

            it.register(
                MutationEntities.parasyticLouse,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                { entityType, serverLevel, spawnType, pos, random ->
                    serverLevel.difficulty != Difficulty.PEACEFUL &&
                            Mob.checkMobSpawnRules(entityType, serverLevel, spawnType, pos, random) &&
                            serverLevel.getNearestPlayer(pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5, 5.0, false) == null
                },
                RegisterSpawnPlacementsEvent.Operation.REPLACE,
            )
        }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tab == CREATIVE_MODE_TAB) {
                for (item in MutationItems.entries) {
                    it.accept(item)
                }
            } else if (it.tabKey == CreativeModeTabs.SPAWN_EGGS) {
                for (item in MutationEntities.spawnEggRegistrar.entries) {
                    it.accept(item)
                }
            }
        }

        bus.addListener(RegisterCapabilitiesEvent::class.java) {
            val items = MutationItems.entries.filter { it is TrappedPlants.TrappedPlant }.toTypedArray()

            it.registerItem(TrappedPlants.TrappedPlant.CAPABILITY, { stack, _ ->
                stack.item as TrappedPlants.TrappedPlant
            }, *items)
        }

        bus.addListener(FMLCommonSetupEvent::class.java) {
            it.enqueueWork {
                WitcheryTileEntities.bloodTrap.validBlocks = WitcheryTileEntities.bloodTrap.validBlocks + MutationBlocks.bloodPoppy

                if (ModList.get().isLoaded(WitcheryBrewing.MOD_ID)) {
                    BrewPoisonFrogs.register()
                }
            }
        }

        if (ModList.get().isLoaded(WitcheryBrewing.MOD_ID)) {
            NeoForge.EVENT_BUS.register(OwlBrewingDeliveryHandler)
        }
    }

    companion object {
        const val MODULE_ID = "mutations"
        const val MOD_ID = WitcheryResurrected.MOD_ID + "_" + MODULE_ID

        private val entitySubPredicateTypeRegistrar = ContentRegistrar(Registries.ENTITY_SUB_PREDICATE_TYPE, MOD_ID)
        private val recipeSerializerRegistrar = ContentRegistrar(Registries.RECIPE_SERIALIZER, MOD_ID)

        @JvmStatic
        val addPotions by recipeSerializerRegistrar.register("add_louse_content", AugmentLouseContents::Serializer)

        @JvmField
        val REGISTRIES = RegistryRegistrar()

        @JvmField
        val SOARING = identifier("soaring")

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
    }
}
