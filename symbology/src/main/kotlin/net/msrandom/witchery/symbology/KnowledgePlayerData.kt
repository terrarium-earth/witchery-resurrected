package net.msrandom.witchery.symbology

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.symbology.WitcherySymbology.Companion.requiresKnowledge
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent

object KnowledgePlayerData : MutablePlayerData {
    override val order: Int
        get() = 3

    private val allKnowledgeKnown = SimpleCommandExceptionType("${WitcherySymbology.MOD_ID}.knowledge.all_knowledge_known".asTranslated)

    override fun describe(player: Player): Component {
        val knowledge = WitcherySymbology.acquiredKnowledge[player]

        return if (knowledge.isNotEmpty()) {
            val knowledgeComponent = "".asComponent
            var started = false

            for (effect in knowledge) {
                if (started) {
                    knowledgeComponent.append(", ")
                }

                val description = effect.description

                knowledgeComponent.append(description)

                started = true
            }

            translationComponent("${WitcherySymbology.MOD_ID}.knowledge.known_spells", knowledgeComponent)
        } else {
            "${WitcherySymbology.MOD_ID}.knowledge.no_spells".asTranslated
        }
    }

    override fun LiteralArgumentBuilder<CommandSourceStack>.commandNode(
        context: CommandBuildContext,
        player: (CommandContext<CommandSourceStack>) -> Player
    ): LiteralArgumentBuilder<CommandSourceStack> = executes {
        val player = player(it)

        it.source.sendSuccess({ describe(player) }, true)

        1
    }.then(
        Commands.literal("grant").then(
            Commands.literal("all")
                .executes {
                    val player = player(it)

                    val newKnowledge = mutableListOf<SpellEffect>()

                    for (effect in SpellEffect.REGISTRY) {
                        if (effect.requiresKnowledge) {
                            newKnowledge.add(effect)
                        }
                    }

                    if (newKnowledge.isNotEmpty()) {
                        WitcherySymbology.acquiredKnowledge[player] += newKnowledge

                        it.source.sendSuccess({
                            translationComponent("${WitcherySymbology.MOD_ID}.knowledge.knowledge_granted", newKnowledge.size)
                        }, true)

                        newKnowledge.size
                    } else {
                        throw allKnowledgeKnown.create()
                    }
                }
        )
    )
}
