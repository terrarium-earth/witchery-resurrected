package net.msrandom.witchery.covens.entity

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.datafixers.Products
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.ChatFormatting
import net.minecraft.advancements.AdvancementRewards
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.sendChatMessage
import net.msrandom.witchery.util.translationComponent
import net.neoforged.bus.api.IEventBus
import java.util.*

data class CommonCovenQuestOptions(
    val level: Int,
    val repeat: Boolean,
    val betrayalChance: NumberProvider,
    val betrayalAction: Optional<CovenQuestBetrayalAction>,
    val rewards: AdvancementRewards,
    val betrayalMessages: List<Component>,
) {
    companion object {
        @JvmField
        val CODEC: MapCodec<CommonCovenQuestOptions> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("level").forGetter(CommonCovenQuestOptions::level),
                Codec.BOOL.optionalFieldOf("repeat", false).forGetter(CommonCovenQuestOptions::repeat),
                NumberProviders.CODEC.optionalFieldOf("betrayal_chance", ConstantValue.exactly(0f)).forGetter(CommonCovenQuestOptions::betrayalChance),
                CovenQuestBetrayalAction.CODEC.optionalFieldOf("betrayal_action").forGetter(CommonCovenQuestOptions::betrayalAction),
                AdvancementRewards.CODEC.optionalFieldOf("rewards", AdvancementRewards.EMPTY).forGetter(CommonCovenQuestOptions::rewards),
                ComponentSerialization.CODEC.listOf().optionalFieldOf("betrayal_messages", listOf()).forGetter(CommonCovenQuestOptions::betrayalMessages),
            ).apply(it, ::CommonCovenQuestOptions)
        }
    }
}

abstract class CovenQuest(val options: CommonCovenQuestOptions) {
    companion object {
        @JvmField
        val DIRECT_CODEC: Codec<CovenQuest> = CovenQuestSerializer.REGISTRY.byNameCodec().dispatch(CovenQuest::type, CovenQuestSerializer<*>::codec)

        @JvmField
        val REGISTRY = WitcheryCovens.REGISTRIES.data(WitcheryCovens.identifier("coven_quest"), DIRECT_CODEC)
    }

    abstract val type: CovenQuestSerializer<*>

    open val chatArgs: Array<Any>
        get() = emptyArray()

    open fun refresh(world: Level, witch: EntityCovenWitch, player: Player) {}
    open fun activate(world: Level, witch: EntityCovenWitch, player: Player) {}
    open fun tryCompleteQuest(player: Player, hand: InteractionHand, witch: EntityCovenWitch) = false
}

fun interface CovenQuestSerializer<T : CovenQuest> {
    companion object {
        @JvmField
        val REGISTRY = WitcheryCovens.REGISTRIES.builtIn<CovenQuestSerializer<*>>(WitcheryCovens.identifier("coven_quest_type"))

        fun bootstrap(bus: IEventBus) {
            ContentRegistrar(REGISTRY, WitcheryCovens.MOD_ID).apply {
                register("fight_pet") { FightPetCovenQuest.Serializer }
                register("fetch_item") { FetchItemCovenQuest.Serializer }

                initialize(bus)
            }
        }
    }

    fun codec(): MapCodec<T>
}

class FetchItemCovenQuest(
    private val item: Ingredient,
    private val count: Int,
    private val take: Optional<Int>,
    val progressMessages: List<Component>,
    options: CommonCovenQuestOptions,
) : CovenQuest(options) {
    override val type: CovenQuestSerializer<*>
        get() = Serializer

    override val chatArgs: Array<Any> get() = arrayOf(count)

    override fun refresh(world: Level, witch: EntityCovenWitch, player: Player) {
        val itemsAcquired = CovenDataExtensions.questItemsAcquired[player]

        val message = if (progressMessages.isEmpty()) {
            translationComponent("entity.witchery_covens.coven_witch.quest.generic.progress." + (witch.random.nextInt(3) + 1), count - itemsAcquired)
        } else {
            progressMessages[witch.random.nextInt(progressMessages.size)]
        }

        witch.talk(message, player)
    }

    override fun tryCompleteQuest(player: Player, hand: InteractionHand, witch: EntityCovenWitch): Boolean {
        val stack = player.getItemInHand(hand)

        if (!item.test(stack)) {
            return false
        }

        val itemsAcquired = CovenDataExtensions.questItemsAcquired[player]

        val itemsNeeded = this.count - itemsAcquired

        val itemsUsed = if (player.abilities.instabuild) {
            this.count
        } else {
            val take = this.take.orElse(this.count)!!

            val value = itemsNeeded.coerceAtMost(stack.count)

            if (itemsAcquired < take) {
                stack.shrink((take - itemsAcquired).coerceAtMost(stack.count))
            }

            value
        }

        val newItemsAcquired = itemsAcquired + itemsUsed
        if (newItemsAcquired >= this.count) {
            CovenDataExtensions.questItemsAcquired[player] = 0

            return true
        }

        CovenDataExtensions.questItemsAcquired[player] = itemsAcquired

        player.sendChatMessage(translationComponent(witch.getMessage("items_needed"), witch.customName!!, itemsNeeded).withStyle(ChatFormatting.BLUE))
        return false
    }

    object Serializer : CovenQuestSerializer<FetchItemCovenQuest> {
        override fun codec(): MapCodec<FetchItemCovenQuest> = RecordCodecBuilder.mapCodec {
            it.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(FetchItemCovenQuest::item),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(FetchItemCovenQuest::count),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("take").forGetter(FetchItemCovenQuest::take),
                ComponentSerialization.CODEC.listOf().optionalFieldOf("progress_messages", listOf()).forGetter(FetchItemCovenQuest::progressMessages),
                CommonCovenQuestOptions.CODEC.forGetter(CovenQuest::options),
            ).apply(it, ::FetchItemCovenQuest)
        }
    }
}
