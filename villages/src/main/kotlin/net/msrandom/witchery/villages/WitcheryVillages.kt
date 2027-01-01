package net.msrandom.witchery.villages

import com.google.common.collect.ImmutableSet
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.world.entity.npc.VillagerProfession
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Items
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.villages.block.VillageBlocks
import net.msrandom.witchery.villages.entity.EntityVillageGuard
import net.msrandom.witchery.villages.world.SetBookshopBooksProcessor
import net.msrandom.witchery.villages.world.SetVillageBannerPatternsFunctions
import net.msrandom.witchery.villages.world.VillageBrandingProcessor
import net.msrandom.witchery.villages.world.WallStructurePoolElement
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent

@Mod(WitcheryVillages.MOD_ID)
class WitcheryVillages(bus: IEventBus) {
    init {
        ContentRegistrar(Registries.STRUCTURE_POOL_ELEMENT, MOD_ID).apply {
            register("wall_start", WallStructurePoolElement::TYPE)

            initialize(bus)
        }

        ContentRegistrar(Registries.LOOT_FUNCTION_TYPE, MOD_ID).apply {
            register("set_structure_banner_patterns", SetVillageBannerPatternsFunctions::TYPE)

            initialize(bus)
        }

        ContentRegistrar(Registries.STRUCTURE_PROCESSOR, MOD_ID).apply {
            register("set_structure_banner_patterns", VillageBrandingProcessor::TYPE)
            register("set_item_frame_loot", SetBookshopBooksProcessor::TYPE)

            initialize(bus)
        }

        arrayOf(
            VillageBlocks,
            VillageBlocks.itemRegistrar,
            entityTypeRegistrar,
            spawnEggRegistrar,
            poiTypeRegistrar,
            villagerProfessionRegistrar,
        ).forEach { it.initialize(bus) }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tab == CREATIVE_MODE_TAB) {
                for (item in VillageBlocks.itemRegistrar.entries) {
                    it.accept(item)
                }
            }

            if (it.tabKey == CreativeModeTabs.SPAWN_EGGS) {
                for (item in spawnEggRegistrar.entries) {
                    it.accept(item)
                }
            }
        }

        bus.addListener(RegisterDataMapTypesEvent::class.java) {
            it.register(JigsawStructureModifier.DATA_MAP)
        }

        NeoForge.EVENT_BUS.register(CommonEvents)
    }

    companion object {
        const val MODULE_ID = "villages"
        const val MOD_ID = WitcheryResurrected.MOD_ID + "_" + MODULE_ID

        val spawnEggRegistrar = ContentRegistrar(Registries.ITEM, WitcheryVillages.MOD_ID)

        private val entityTypeRegistrar = ContentRegistrar(Registries.ENTITY_TYPE, WitcheryVillages.MOD_ID)
        private val villagerProfessionRegistrar = ContentRegistrar(Registries.VILLAGER_PROFESSION, MOD_ID)
        private val poiTypeRegistrar = ContentRegistrar(Registries.POINT_OF_INTEREST_TYPE, MOD_ID)

        @JvmStatic
        val apothecaryPoi = poiTypeRegistrar.register("apothecary") {
            PoiType(
                WitcheryBlocks.WITCHES_OVEN.stateDefinition.possibleStates.toSet(),
                1,
                1,
            )
        }

        @JvmStatic
        val apothecary by villagerProfessionRegistrar.register("apothecary") {
            VillagerProfession(
                "$MOD_ID.apothecary",
                { it == apothecaryPoi },
                { it == apothecaryPoi },
                ImmutableSet.of(
                    WitcheryIngredientItems.DOG_TONGUE,
                    WitcheryIngredientItems.BAT_WOOL,
                    WitcheryIngredientItems.MANDRAKE_ROOT,
                    WitcheryIngredientItems.BELLADONNA,
                    Items.OAK_SAPLING,
                    Items.SPRUCE_SAPLING,
                    Items.BIRCH_SAPLING,
                ),
                ImmutableSet.of(),
                null,
            )
        }

        @JvmStatic
        val villageGuard by WitcheryEntities.createMob(
            entityTypeRegistrar,
            spawnEggRegistrar,
            "guard",
            EntityType.Builder
                .of(::EntityVillageGuard, MobCategory.CREATURE)
                .sized(0.6f, 1.8f),
            0x222222 to 0x513830,
        ) {
            Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
        }

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)
    }
}
