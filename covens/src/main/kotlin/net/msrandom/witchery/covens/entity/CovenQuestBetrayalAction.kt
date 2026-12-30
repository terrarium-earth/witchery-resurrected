package net.msrandom.witchery.covens.entity

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.component.CustomData
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.rite.curse.Curse

interface CovenQuestBetrayalAction {
    val type: Type

    fun betray(witch: EntityCovenWitch, player: Player)

    companion object {
        @JvmField
        val CODEC: Codec<CovenQuestBetrayalAction> = Type.REGISTRY.byNameCodec().dispatch(CovenQuestBetrayalAction::type, Type::codec)
    }

    data class Type(val codec: MapCodec<out CovenQuestBetrayalAction>) {
        companion object {
            @JvmField
            val REGISTRY = WitcheryCovens.REGISTRIES.builtIn<Type>(WitcheryCovens.identifier("coven_quest_betrayal_action_type"))
        }
    }
}

class RunCommandBetrayalAction(val command: String) : CovenQuestBetrayalAction {
    override val type
        get() = TYPE

    override fun betray(witch: EntityCovenWitch, player: Player) {
        val commandSourceStack = witch.createCommandSourceStack()

        witch.server!!.commands.performPrefixedCommand(commandSourceStack, command)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RunCommandBetrayalAction> = Codec.STRING
            .fieldOf("command")
            .xmap(::RunCommandBetrayalAction, RunCommandBetrayalAction::command)

        @JvmField
        val TYPE = CovenQuestBetrayalAction.Type(CODEC)
    }
}

class CursePlayerBetrayalAction(
    val curses: SimpleWeightedRandomList<HolderSet<Curse>>,
) : CovenQuestBetrayalAction {
    override val type
        get() = TYPE

    override fun betray(witch: EntityCovenWitch, player: Player) {
        val curses = curses.getRandomValue(witch.random).orElseThrow()
        val curse = curses.getRandomElement(witch.random).orElseThrow()
        val level = witch.random.nextInt(2) + 2

        WitcheryDataExtensions.curses[player] += (curse to level)
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<CursePlayerBetrayalAction> = SimpleWeightedRandomList
            .wrappedCodec(
                ExtraCodecs.nonEmptyHolderSet(
                    RegistryCodecs.homogeneousList(Curse.REGISTRY.key())
                )
            )
            .fieldOf("curses")
            .xmap(::CursePlayerBetrayalAction, CursePlayerBetrayalAction::curses)

        @JvmField
        val TYPE = CovenQuestBetrayalAction.Type(CODEC)
    }
}

class SetCustomDataCovenBetrayal(val customData: CustomData) : CovenQuestBetrayalAction {
    override val type: CovenQuestBetrayalAction.Type
        get() = CovenQuestBetrayalActions.setData

    override fun betray(
        witch: EntityCovenWitch,
        player: Player,
    ) = customData.loadInto(witch)

    companion object {
        @JvmField
        val CODEC: MapCodec<SetCustomDataCovenBetrayal> =
            CustomData.CODEC
                .fieldOf("custom_data")
                .xmap(::SetCustomDataCovenBetrayal, SetCustomDataCovenBetrayal::customData)

        @JvmField
        val TYPE = CovenQuestBetrayalAction.Type(CODEC)
    }
}

object CovenQuestBetrayalActions : ContentRegistrar<CovenQuestBetrayalAction.Type>(CovenQuestBetrayalAction.Type.REGISTRY, WitcheryCovens.MOD_ID) {
    val curse by registering(CursePlayerBetrayalAction::TYPE)
    val setData by registering(SetCustomDataCovenBetrayal::TYPE)
    val command by registering(RunCommandBetrayalAction::TYPE)
}
