package net.msrandom.witchery.dreams

import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Mth
import net.minecraft.util.Unit
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.SpawnPlacementTypes
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.EntityGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.phys.Vec3
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.DataComponentTypeRegistrar.registering
import net.msrandom.kotlinutils.registry.MenuTypeRegistrar.register
import net.msrandom.kotlinutils.registry.RegistryRegistrar
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.block.entity.DreamBlockEntities
import net.msrandom.witchery.dreams.curse.TaintedDreamsCurse
import net.msrandom.witchery.dreams.curse.WakingNightmareCurse
import net.msrandom.witchery.dreams.entity.DreamEntities
import net.msrandom.witchery.dreams.entity.DreamsEntityDataSerializers
import net.msrandom.witchery.dreams.fluid.DreamFluids
import net.msrandom.witchery.dreams.integration.DreamsMutationsWitcheryIntegration
import net.msrandom.witchery.dreams.integration.DreamsWitcheryIntegration
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.dreams.sound.DreamSounds
import net.msrandom.witchery.dreams.rite.RiteEffectManifestation
import net.msrandom.witchery.dreams.world.SpiritWorldChunkGenerator
import net.msrandom.witchery.dreams.world.DimensionFilter
import net.msrandom.witchery.dreams.world.DisturbanceLootCondition
import net.msrandom.witchery.dreams.world.SpiritWorldBiomeSource
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.integration.IntegrationManager
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.recipe.WitcheryRecipeType
import net.msrandom.witchery.rite.curse.Curse
import net.msrandom.witchery.rite.effect.RiteEffectType
import net.msrandom.witchery.util.getValue
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries

@Mod(WitcheryDreams.MOD_ID)
class WitcheryDreams(bus: IEventBus) {
    init {
        NightmareType.REGISTRY
        REGISTRIES.initialize(bus)

        ContentRegistrar(Registries.LOOT_CONDITION_TYPE, MOD_ID).apply {
            register("nightmare_disturbance", DisturbanceLootCondition::TYPE)

            initialize(bus)
        }

        ContentRegistrar(Registries.PLACEMENT_MODIFIER_TYPE, MOD_ID).apply {
            register("dimension", DimensionFilter::TYPE)

            initialize(bus)
        }

        ContentRegistrar(Registries.BIOME_SOURCE, MOD_ID).apply {
            register("layered", SpiritWorldBiomeSource::CODEC)

            initialize(bus)
        }

        ContentRegistrar(Registries.CHUNK_GENERATOR, MOD_ID).apply {
            register("spirit_world", SpiritWorldChunkGenerator::CODEC)

            initialize(bus)
        }

        ContentRegistrar(NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_ID).apply {
            register("replace", ReplaceItemsLootModifier::CODEC)

            initialize(bus)
        }

        arrayOf(
            DreamFluids,
            DreamFluids.typeRegistrar,
            DreamBlocks,
            DreamItems,
            DreamSounds,
            DreamBlockEntities,
            DreamEntities,
            DreamEntities.spawnEggRegistrar,
            DreamsDataExtensions,
            NightmareProbabilityNodeTypes,
            PitTrapMap.attachmentTypeRegistrar,
            recipeSerializerRegistrar,
            recipeTypeRegistrar,
            curseRegistrar,
            mobEffectsRegistrar,
            containersRegistrar,
            componentRegistrar,
            riteEffectTypeRegistrar,
            DreamsEntityDataSerializers,
        ).forEach {
            it.initialize(bus)
        }

        MutablePlayerData.register(identifier("manifestation_ticks"), ManifestationMutablePlayerData)
        IntegrationManager.register(null, ::DreamsWitcheryIntegration, ::DreamsMutationsWitcheryIntegration)

        bus.addListener(RegisterSpawnPlacementsEvent::class.java) {
            it.register(WitcheryEntities.wanderingSpirit, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, { _, serverLevel, spawnType, pos, random ->
                val seaLevelOffset = serverLevel.height * 0.01171875f

                serverLevel.level.dimension() == SPIRIT_WORLD &&
                        pos.y >= serverLevel.seaLevel - seaLevelOffset &&
                        serverLevel.getBlockState(pos.below()).`is`(SPIRITS_SPAWNABLE_ON) &&
                        (MobSpawnType.ignoresLightRequirements(spawnType) || Animal.isBrightEnoughToSpawn(
                            serverLevel,
                            pos
                        )) &&
                        random.nextInt(10) == 0
            }, RegisterSpawnPlacementsEvent.Operation.REPLACE)
        }

        // TODO THIS IS VERY BROKEN
//        bus.addListener(FMLCommonSetupEvent::class.java) {
//            it.enqueueWork {
//                EntityAlwaysVisibleManager.addPredicate {
//                    it is EntitySleepingBody
//                }
//            }
//        }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tab == CREATIVE_MODE_TAB) {
                for (item in DreamItems.entries) {
                    it.accept(item)
                }

                it.accept(ItemStack(Items.APPLE).apply {
                    set(sleepingCurse, Unit.INSTANCE)
                })
            }

            if (it.tab == CreativeModeTabs.SPAWN_EGGS) {
                for (item in DreamEntities.spawnEggRegistrar.entries) {
                    it.accept(item)
                }
            }
        }

        bus.addListener(RegisterCapabilitiesEvent::class.java) {
            val items = DreamItems.entries.filter { it is TrappedPlants.TrappedPlant }.toTypedArray()

            it.registerItem(TrappedPlants.TrappedPlant.CAPABILITY, { stack, _ ->
                stack.item as TrappedPlants.TrappedPlant
            }, *items)
        }
    }

    companion object {
        const val MODULE_ID = "dreams"
        const val MOD_ID = WitcheryResurrected.MOD_ID + "_" + MODULE_ID

        @JvmField
        val REGISTRIES = RegistryRegistrar()

        @JvmField
        val SPIRITS_SPAWNABLE_ON: TagKey<Block> = TagKey.create(Registries.BLOCK, identifier("spirits_spawnable_on"))

        @JvmField
        val SPIRIT_WORLD: ResourceKey<Level> = ResourceKey.create(Registries.DIMENSION, identifier("spirit_world"))

        @JvmField
        val SPIRIT_WORLD_SPECIAL_EFFECTS: ResourceLocation = SPIRIT_WORLD.location()

        private val recipeTypeRegistrar = ContentRegistrar(Registries.RECIPE_TYPE, MOD_ID)
        private val recipeSerializerRegistrar = ContentRegistrar(Registries.RECIPE_SERIALIZER, WitcheryDreams.MOD_ID)
        private val curseRegistrar = ContentRegistrar(Curse.REGISTRY, MOD_ID)
        private val containersRegistrar = ContentRegistrar(Registries.MENU, MOD_ID)
        private val mobEffectsRegistrar = ContentRegistrar(Registries.MOB_EFFECT, MOD_ID)
        private val componentRegistrar = ContentRegistrar(Registries.DATA_COMPONENT_TYPE, MOD_ID)
        private val riteEffectTypeRegistrar = ContentRegistrar(RiteEffectType.REGISTRY, MOD_ID)

        @JvmStatic
        val wakingNightmare = curseRegistrar.register("waking_nightmare", ::WakingNightmareCurse)

        @JvmStatic
        val taintedDreams = curseRegistrar.register("tainted_dreams", ::TaintedDreamsCurse)

        @JvmStatic
        val spinningWheelSerializer by recipeSerializerRegistrar.register("spinning_wheel", SpinningWheelRecipe::Serializer)

        @JvmStatic
        val spinningWheelType by recipeTypeRegistrar.register("spinning_wheel") { WitcheryRecipeType(::spinningWheelSerializer) }

        @JvmStatic
        val spinningWheelContainer by containersRegistrar.register("spinning_wheel", ::ContainerSpinningWheel)

        @JvmStatic
        val cauldronPitTrapSerializer by recipeSerializerRegistrar.register("pit_trap", PitTrapCauldronRecipe::Serializer)

        @JvmStatic
        val wakingNightmareMobEffect = mobEffectsRegistrar.register<MobEffect>("waking_nightmare") {
            WitcheryPotion(MobEffectCategory.HARMFUL, 0x19969).setPermanent().setIncurable()
        }

        @JvmStatic
        val barkCharges: DataComponentType<Int> by componentRegistrar.registering<Int> {
            persistent(ExtraCodecs.NON_NEGATIVE_INT)
        }

        @JvmStatic
        val pitTrap: DataComponentType<Unit> by componentRegistrar.registering<Unit> {
            persistent(Unit.CODEC)
        }

        @JvmStatic
        val sleepingCurse: DataComponentType<Unit> by componentRegistrar.registering<Unit> {
            persistent(Unit.CODEC)
        }

        lateinit var clientPlayer: () -> Player?

        @JvmStatic
        val manifestation by riteEffectTypeRegistrar.registering(RiteEffectManifestation::TYPE)

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
    }
}

val Player.hasNightmare get() = DreamsDataExtensions.NIGHTMARE_TYPES[this].isNotEmpty()

fun EntityGetter.nightmareEffectStrength(pos: Vec3, partialTick: Float, range: (NightmareType) -> Float) = players().sumOf { player ->
    val nightmares = DreamsDataExtensions.NIGHTMARE_TYPES[player]

    if (nightmares.isEmpty()) {
        return@sumOf 0.0
    }

    nightmares.minOf { nightmareType ->
        val range = range(nightmareType.value())
        val rangeSq = range * range
        ((rangeSq - pos.distanceToSqr(player.getPosition(partialTick))).coerceAtLeast(0.0) / rangeSq)
    }
}

fun Level.localizedNightmareTimeOfDay(pos: Vec3, partialTick: Float): Float {
    return (1 - nightmareEffectStrength(pos, partialTick, NightmareType::darknessRange).toFloat()) * 0.5f + 0.5f
}

fun Level.clientNightmareTimeOfDay(clientPlayer: Player?, pos: Vec3, partialTick: Float): Float {
    if (clientPlayer != null && WitcheryDataExtensions.curses[clientPlayer].getOrDefault(WitcheryDreams.taintedDreams, 0) > 0) {
        return 0.5f
    }

    return localizedNightmareTimeOfDay(pos, partialTick)
}

fun Level.localizedNightmareSkyDarken(pos: BlockPos): Int {
    val timeOfDay = localizedNightmareTimeOfDay(pos.center, 1f)

    val rainModifier = 1.0 - (getRainLevel(1.0f) * 5.0f).toDouble() / 16.0
    val thunderModifier = 1.0 - (getThunderLevel(1.0f) * 5.0f).toDouble() / 16.0

    val timeOfDayModifier = 0.5 + 2.0 * Mth.clamp(
        Mth.cos(timeOfDay * (Math.PI.toFloat() * 2f)).toDouble(),
        -0.25,
        0.25,
    )

    val skyDarken = ((1.0 - timeOfDayModifier * rainModifier * thunderModifier) * 11.0).toInt()

    return skyDarken
}

val Level.globalNightmareTimeOfDay: Float
    get() {
        val nightmare = if (isClientSide) {
            val localPlayerHasNightmare = WitcheryDreams.clientPlayer()
                ?.let(DreamsDataExtensions.NIGHTMARE_TYPES::get)
                ?.isNotEmpty()
                ?: false

            localPlayerHasNightmare
        } else {
            val serverHasNightmare = players().any(Player::hasNightmare)

            serverHasNightmare
        }

        return if (nightmare) {
            0.5f
        } else {
            1.0f
        }
    }

fun infect(player: Player, nightmareType: Holder<NightmareType>) {
    DreamsDataExtensions.NIGHTMARE_TYPES[player] += nightmareType
    // TODO special infection effects
}
