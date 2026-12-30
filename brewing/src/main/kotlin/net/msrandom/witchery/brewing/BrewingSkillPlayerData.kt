package net.msrandom.witchery.brewing

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.util.translationComponent
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.DeferredHolder

sealed class BrewingSkillPlayerData(
    private val kind: String,
    private val attachment: DeferredHolder<AttachmentType<*>, AttachmentType<Int>>,
) : MutablePlayerData {
    override fun describe(player: Player): Component {
        val skill = attachment[player]

        return translationComponent("${WitcheryBrewing.MOD_ID}.skill.$kind", skill)
    }

    override fun LiteralArgumentBuilder<CommandSourceStack>.commandNode(
        context: CommandBuildContext,
        player: (CommandContext<CommandSourceStack>) -> Player
    ): LiteralArgumentBuilder<CommandSourceStack> = executes {
        val player = player(it)

        it.source.sendSuccess({ describe(player) }, true)

        1
    }.then(Commands.literal("set").then(Commands.argument("value", IntegerArgumentType.integer(0, 100)).executes {
        val player = player(it)
        val skill = IntegerArgumentType.getInteger(it, "value")

        attachment[player] = skill

        it.source.sendSuccess({ describe(player) }, true)

        1
    }))
}

object BottlingSkillPlayerData : BrewingSkillPlayerData("bottling", WitcheryBrewing.BOTTLING_SKILL) {
    override val order: Int
        get() = 5
}

object ThrowingSkillPlayerData : BrewingSkillPlayerData("throwing", WitcheryBrewing.THROWING_SKILL) {
    override val order: Int
        get() = 6
}
