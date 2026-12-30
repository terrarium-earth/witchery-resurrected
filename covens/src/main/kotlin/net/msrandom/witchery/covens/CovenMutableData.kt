package net.msrandom.witchery.covens

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.ResourceKeyArgument
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.MAX_COVEN_SIZE
import net.msrandom.witchery.covens.entity.CovenDataExtensions
import net.msrandom.witchery.covens.entity.CovenWitchData
import net.msrandom.witchery.covens.entity.CovenWitchVariant
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

object CovenMutableData : MutablePlayerData {
    override val order: Int
        get() = 1

    private val covenFull = SimpleCommandExceptionType("${WitcheryCovens.MOD_ID}.coven.coven_full".asTranslated)

    private val invalidVariant = DynamicCommandExceptionType {
        translationComponent("${WitcheryCovens.MOD_ID}.coven.invalid_variant", it)
    }

    override fun describe(player: Player): Component {
        val covenSize = CovenDataExtensions.covenWitches[player].size

        return if (covenSize > 0) {
            if (covenSize == 1) {
                "${WitcheryCovens.MOD_ID}.coven.single_coven_witch".asTranslated
            } else {
                translationComponent("${WitcheryCovens.MOD_ID}.coven.coven_size", covenSize)
            }
        } else {
            ("${WitcheryCovens.MOD_ID}.coven.no_coven").asTranslated
        }
    }

    private fun addCovenMember(context: CommandContext<CommandSourceStack>, player: Player, name: String?) {
        val coven = CovenDataExtensions.covenWitches[player]

        if (coven.size >= MAX_COVEN_SIZE) {
            throw covenFull.create()
        }

        @Suppress("UNCHECKED_CAST")
        val variantKey =
            context.getArgument("variant", ResourceKey::class.java) as ResourceKey<CovenWitchVariant>

        val variantRegistry = context.source.registryAccess().registryOrThrow(CovenWitchVariant.REGISTRY)
        val variant = variantRegistry.getHolder(variantKey).getOrNull() ?: throw invalidVariant.create(variantKey)

        val id = UUID.randomUUID()

        val name = name?.asComponent ?: CovenWitchData.pickName(context.source.level.random, variant)

        CovenDataExtensions.covenWitches[player] += CovenWitchData(
            name,
            variant,
            id,
        )

        context.source.sendSuccess({
            translationComponent(
                "${WitcheryCovens.MOD_ID}.coven.added",
                name,
                id.toString(),
            )
        }, true)
    }

    override fun LiteralArgumentBuilder<CommandSourceStack>.commandNode(
        context: CommandBuildContext,
        player: (CommandContext<CommandSourceStack>) -> Player
    ): LiteralArgumentBuilder<CommandSourceStack> = executes {
        val player = player(it)

        val coven = CovenDataExtensions.covenWitches[player]

        val description = if (coven.isEmpty()) {
            "${WitcheryCovens.MOD_ID}.coven.no_coven".asTranslated
        } else {
            var description = "${WitcheryCovens.MOD_ID}.coven.list".asTranslated

            for ((name, variant, id) in coven) {
                description = description.append("\n").append(
                    translationComponent(
                        "${WitcheryCovens.MOD_ID}.coven.description",
                        name,
                        id,
                        variant
                    )
                )
            }

            description
        }

        it.source.sendSuccess({ description }, true)

        coven.size + 1
    }.then(
        Commands.literal("add")
            .then(
                Commands.argument("variant", ResourceKeyArgument.key(CovenWitchVariant.REGISTRY))
                    .executes {
                        addCovenMember(it, player(it), null)

                        1
                    }
                    .then(
                        Commands.argument("name", StringArgumentType.string())
                            .executes {
                                val name = StringArgumentType.getString(it, "name")

                                addCovenMember(it, player(it), name)

                                1
                            }
                    )
            ),
    )
    /*
    TODO (release)
    .then(Commands.literal("remove"))
    .then(Commands.literal("clear"))
     */
}
