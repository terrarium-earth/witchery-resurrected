package net.msrandom.witchery.dreams

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.TimeArgument
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent

object ManifestationMutablePlayerData : MutablePlayerData {
    override val order: Int
        get() = -10

    override fun describe(player: Player): Component {
        val timeRemaining = DreamsDataExtensions.MANIFESTATION_TICKS_REMAINING[player]

        return if (timeRemaining > 0) {
            translationComponent("${WitcheryDreams.MOD_ID}.manifestation.can_manifest", timeRemaining / 20)
        } else {
            "${WitcheryDreams.MOD_ID}.manifestation.can_not_manifest".asTranslated
        }
    }

    override fun LiteralArgumentBuilder<CommandSourceStack>.commandNode(
        context: CommandBuildContext,
        player: (CommandContext<CommandSourceStack>) -> Player
    ): LiteralArgumentBuilder<CommandSourceStack> = executes {
        val player = player(it)

        val ticks = DreamsDataExtensions.MANIFESTATION_TICKS_REMAINING[player]

        it.source.sendSuccess({ translationComponent("commands.${WitcheryDreams.MOD_ID}.manifestation_ticks", ticks) }, true)

        1
    }.then(
        Commands.literal("set")
            .then(
                Commands
                    .argument("manifestationTicks", TimeArgument.time())
                    .executes {
                        val player = player(it)

                        val ticks = IntegerArgumentType.getInteger(it, "manifestationTicks")

                        DreamsDataExtensions.MANIFESTATION_TICKS_REMAINING[player] = ticks

                        it.source.sendSuccess({ "commands.${WitcheryDreams.MOD_ID}.manifestation_ticks.set".asTranslated }, true)

                        1
                    }
            )
    )
}
