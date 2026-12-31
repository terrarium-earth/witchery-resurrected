package net.msrandom.witchery.covens.data

import net.minecraft.advancements.AdvancementRewards
import net.msrandom.witchery.covens.WitcheryCovens
import net.minecraft.core.HolderSet
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.resources.RegistryOps
import net.minecraft.resources.ResourceKey
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.msrandom.witchery.covens.entity.*
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.data.rites.WitcheryCurses
import net.msrandom.witchery.init.items.*
import net.msrandom.witchery.rite.curse.Curse
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.msrandom.witchery.util.asTranslated
import java.util.*

@JvmField
internal val BOUND_DEATH_PROTECTION_POPPET_REWARD = ResourceKey.create(Registries.LOOT_TABLE, WitcheryCovens.identifier("bound_death_protection_poppet_quest_reward"))

fun provideCovenQuests(context: BootstrapContext<CovenQuest>) {
    fun register(name: String, quest: CovenQuest) =
        context.register(ResourceKey.create(CovenQuest.REGISTRY, WitcheryCovens.identifier(name)), quest)

    fun register(name: String, item: Item, count: Int, level: Int, betrayalChance: Float, betrayalMessage: String? = null) =
        register(
            name,
            FetchItemCovenQuest(
                Ingredient.of(item),
                count,
                Optional.empty(),
                emptyList(),
                CommonCovenQuestOptions(
                    level,
                    false,
                    ConstantValue.exactly(betrayalChance),
                    Optional.empty(),
                    AdvancementRewards.EMPTY,
                    betrayalMessage?.let { listOf(it.asTranslated) } ?: emptyList(),
                )
            ),
        )

    fun registerSeerStone(id: String) {
        register(
            "seer_stone_$id",
            FetchItemCovenQuest(
                Ingredient.of(WitcheryCovens.seerStone),
                2,
                Optional.of(1),
                listOf("entity.witchery_covens.coven_witch.quest.seer_stone.progress".asTranslated),
                CommonCovenQuestOptions(
                    0,
                    true,
                    ConstantValue.exactly(0f),
                    Optional.empty(),
                    AdvancementRewards.EMPTY,
                    emptyList(),
                )
            )
        )
    }

    registerSeerStone("1")
    registerSeerStone("2")
    registerSeerStone("3")
    registerSeerStone("4")
    registerSeerStone("5")

    // registerSeerStone("reformed")

    register("bone", Items.BONE, 30, 1, 0f)
    register("mandrake_root", WitcheryIngredientItems.MANDRAKE_ROOT, 5, 1, 0f)
    register("belladonna", WitcheryIngredientItems.BELLADONNA, 5, 1, 0f)
    register("tongue_of_dog", WitcheryIngredientItems.DOG_TONGUE, 5, 1, 0f)
    register("wool_of_bat", WitcheryIngredientItems.BAT_WOOL, 5, 1, 0f)

    register(
        "spider",
        FightPetCovenQuest(
            EntityType.SPIDER,
            emptyMap(),
            CommonCovenQuestOptions(
                1,
                false,
                ConstantValue.exactly(0f),
                Optional.empty(),
                AdvancementRewards.EMPTY,
                emptyList(),
            )
        )
    )

    register(
        "zombie",
        FightPetCovenQuest(
            EntityType.ZOMBIE,
            mapOf(EquipmentSlot.HEAD to ItemStack(Items.SKELETON_SKULL)),
            CommonCovenQuestOptions(
                1,
                false,
                ConstantValue.exactly(0f),
                Optional.empty(),
                AdvancementRewards.EMPTY,
                emptyList(),
            )
        )
    )

    register("spectral_dust", WitcheryGeneralItems.spectralDust, 5, 2, 0.01f, "entity.witchery_covens.coven_witch.quest.spectral_dust.tricked")
    register("breath_of_the_goddess", WitcheryFumeItems.GODDESS_BREATH, 5, 2, 0.01f)
    register("exhale_of_the_horned_one", WitcheryFumeItems.HORNED_ONE_EXHALE, 5, 2, 0.01f)
    register("odor_of_purity", WitcheryFumeItems.PURITY_ODOR, 5, 2, 0.01f)
    register("whiff_of_magic", WitcheryFumeItems.MAGIC_WHIFF, 5, 2, 0.01f)
    register("mutandis_extremis", WitcheryIngredientItems.mutandisExtremis, 4, 2, 0.01f)

    register("demon_heart", WitcheryBlocks.DEMON_HEART.asItem(), 1, 3, 0.2f, "entity.witchery_covens.coven_witch.quest.demon_heart.tricked")
    register("brew_of_the_grotesque", WitcheryBrewItems.GROTESQUE_BREW, 5, 3, 0.1f, "entity.witchery_covens.coven_witch.quest.brew_of_the_grotesque.tricked")
    // register("witch_robes", WitcheryEquipmentItems.WITCH_ROBES, 1, 3, 0.03f)
    //register("brew_of_sleeping", WitcheryEquipmentItems.WITCH_ROBES, 1, 3, 0.03f)

    val registryOps = RegistryOps.create(NbtOps.INSTANCE, object : RegistryOps.RegistryInfoLookup {
        override fun <T> lookup(registryKey: ResourceKey<out Registry<out T>>) =
            context.registryLookup(registryKey).map(RegistryOps.RegistryInfo<T>::fromRegistryLookup)
    })

    register(
        "mystic_branch", FetchItemCovenQuest(
            Ingredient.of(SymbologyItems.mysticBranch),
            1,
            Optional.empty(),
            emptyList(),
            CommonCovenQuestOptions(
                3,
                false,
                ConstantValue.exactly(0.03f),
                Optional.of(
                    SetCustomDataCovenBetrayal(
                        CustomData.of(CompoundTag().apply {
                            put("HandItems", ListTag().apply {
                                add(
                                    ItemStack.CODEC.encodeStart(
                                        registryOps,
                                        ItemStack(SymbologyItems.mysticBranch)
                                    ).orThrow
                                )
                            })
                        })
                    )
                ),
                AdvancementRewards.EMPTY,
                listOf("entity.witchery_covens.coven_witch.quest.mystic_branch.tricked".asTranslated),
            )
        )
    )
    //register("eye_of_newt", WitcheryEquipmentItems.WITCH_ROBES, 1, 3, 0.03f)
    // register("owlets_wing", WitcheryEquipmentItems.WITCH_ROBES, 1, 3, 0.03f)
    register("necromantic_stone", DreamItems.necromanticStone, 1, 3, 0.05f, "entity.witchery_covens.coven_witch.quest.necromantic_stone.tricked")

    val taglockKitBetrayalCurses = SimpleWeightedRandomList
        .builder<HolderSet<Curse>>()
        .add(
            HolderSet.direct(
                WitcheryCurses.holder(WitcheryCurses::insanity),
                WitcheryCurses.holder(WitcheryCurses::sinking)
            ), 6
        )
        .add(HolderSet.direct(WitcheryCurses.holder(WitcheryCurses::misfortune)), 5)
        .add(HolderSet.direct(WitcheryCurses.holder(WitcheryCurses::overheating)), 1)
        .build()

/*    register(
        "bound_taglock_kit",
        FetchItemCovenQuest(
            Ingredient.of(WitcheryGeneralItems.BOUND_TAGLOCK_KIT),
            8,
            Optional.empty(),
            emptyList(),
            CommonCovenQuestOptions(
                3,
                false,
                ConstantValue.exactly(0.3f),
                Optional.of(CursePlayerBetrayalAction(taglockKitBetrayalCurses)),
                AdvancementRewards.Builder
                    .loot(BOUND_DEATH_PROTECTION_POPPET_REWARD)
                    .build(),
                listOf(
                    "entity.witchery_covens.coven_witch.quest.bound_taglock_kit.tricked".asTranslated,
                ),
            )
        )
    )*/

    // imp contract, necromantic stone

    register("drop_of_luck", WitcheryFumeItems.LUCK_DROP, 2, 4, 0.05f)
    // filled spectral stone, unused mirror, bark belt, goblin statue

    register("spear_of_the_huntsman", WitcheryGeneralItems.spearOfTheHuntsman, 1, 5, 0f)
    register("nether_star", Items.NETHER_STAR, 1, 5, 0f)
    // register("dragon_scale", Items.END_CRYSTAL, 1, 5, 0f)
    // baba yaga's hat
    // death's hand or armor
    // max level vampire blood or lilith's blood
}
