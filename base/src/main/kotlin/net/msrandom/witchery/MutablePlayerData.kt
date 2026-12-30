package net.msrandom.witchery

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.ResourceKeyArgument
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.entity.familiar.FamiliarInstance
import net.msrandom.witchery.entity.familiar.boundFamiliar
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.translationComponent
import java.util.Optional
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

interface MutablePlayerData {
    val order: Int
        get() = 0

    val seenBySeerStone: Boolean
        get() = true

    fun describe(player: Player): Component

    fun LiteralArgumentBuilder<CommandSourceStack>.commandNode(
        context: CommandBuildContext,
        player: (CommandContext<CommandSourceStack>) -> Player
    ): LiteralArgumentBuilder<CommandSourceStack>

    companion object {
        private val _registry = hashMapOf<ResourceLocation, MutablePlayerData>()

        @JvmStatic
        val registry: Map<ResourceLocation, MutablePlayerData>
            get() = _registry

        fun register(id: ResourceLocation, data: MutablePlayerData) {
            require(id !in registry) {
                "$id is already registered"
            }

            _registry[id] = data
        }

        fun registerDefaults() {
            register(WitcheryResurrected.identifier("familiar"), FamiliarMutablePlayerData)
            register(WitcheryResurrected.identifier("curses"), CursePlayerData)
        }

        fun seerStoneDescribe(player: Player): MutableComponent {
            var text = "".asComponent

            var started = false

            for (data in registry.values.asSequence().sortedBy(MutablePlayerData::order)) {
                if (!data.seenBySeerStone) {
                    continue
                }

                if (started) {
                    text = text.append("\n")
                }

                text.append(data.describe(player))

                started = true
            }

            return text
        }

        fun buildCommand(buildContext: CommandBuildContext): LiteralArgumentBuilder<CommandSourceStack> {
            var argument = Commands.argument("player", EntityArgument.player())

            val player = { context: CommandContext<CommandSourceStack> ->
                EntityArgument.getPlayer(context, "player")
            }

            for ((id, data) in registry) {
                val literal = if (id.namespace == WitcheryResurrected.MOD_ID) {
                    id.path
                } else if (id.namespace.startsWith("${WitcheryResurrected.MOD_ID}_")) {
                    val moduleId = id.namespace.substring("${WitcheryResurrected.MOD_ID}_".length)

                    "$moduleId:${id.path}"
                } else {
                    id.toString()
                }

                with(data) {
                    argument = argument.then(
                        Commands.literal(literal).commandNode(buildContext, player)
                    )
                }
            }

            return Commands
                .literal(WitcheryResurrected.MOD_ID)
                .then(argument)
        }
    }
}

object FamiliarMutablePlayerData : MutablePlayerData {
    private val invalidEntity = DynamicCommandExceptionType {
        translationComponent("${WitcheryResurrected.MOD_ID}.familiar.invalid_entity", it)
    }

    override fun describe(player: Player): Component {
        val familiarInfo = player.boundFamiliar
        val familiarName = WitcheryDataExtensions.FAMILIAR_NAME[player].getOrNull()

        return if (familiarInfo != null && familiarName != null) {
            translationComponent("${WitcheryResurrected.MOD_ID}.familiar.familiar", familiarInfo.entityType.description, familiarName)
        } else {
            "${WitcheryResurrected.MOD_ID}.familiar.no_familiar".asTranslated
        }
    }

    override fun LiteralArgumentBuilder<CommandSourceStack>.commandNode(
        context: CommandBuildContext,
        player: (CommandContext<CommandSourceStack>) -> Player
    ): LiteralArgumentBuilder<CommandSourceStack> = executes {
        val player = player(it)

        val name = WitcheryDataExtensions.FAMILIAR_NAME[player].getOrNull() ?: "??".asComponent
        val familiarInstance = player.boundFamiliar

        if (familiarInstance == null) {
            it.source.sendSuccess({
                "${WitcheryResurrected.MOD_ID}.familiar.no_familiar".asTranslated
            }, true)
            return@executes 1
        }

        it.source.sendSuccess({
            translationComponent(
                "${WitcheryResurrected.MOD_ID}.familiar.detail",
                name,
                familiarInstance.entityType.description,
            )
        }, true)

        1
    }.then(
        Commands.literal("set").then(
            Commands.argument("type",
                ResourceKeyArgument.key(Registries.ENTITY_TYPE))
                .then(
                    Commands.argument("name", StringArgumentType.string())
                        .executes {
                            val player = player(it)
                            val name = StringArgumentType.getString(it, "name")

                            @Suppress("UNCHECKED_CAST")
                            val key = it.getArgument("type", ResourceKey::class.java) as ResourceKey<EntityType<*>>

                            val entity = BuiltInRegistries.ENTITY_TYPE.get(key) ?: throw invalidEntity.create(key)

                            WitcheryDataExtensions.BOUND_FAMILIAR[player] = Optional.of(
                                FamiliarInstance(
                                    entity,
                                    UUID.randomUUID(),
                                    CompoundTag(),
                                    false,
                                )
                            )

                            WitcheryDataExtensions.FAMILIAR_NAME[player] = Optional.of(name.asComponent)

                            it.source.sendSuccess({
                                "${WitcheryResurrected.MOD_ID}.familiar.set".asTranslated
                            }, true)

                            1
                        }
                ),
        )
    )
}

object CursePlayerData : MutablePlayerData {
    override val order: Int
        get() = 10

    override fun describe(player: Player): Component {
        var curseCount = 0
        val playerCurses = WitcheryDataExtensions.curses[player]

        if (playerCurses.isNotEmpty()) {
            val curses = "".asComponent
            for ((curse, level) in playerCurses) {
                val key = curse.key!!.location()

                if (curseCount > 0) {
                    curses.append(", ")
                }

                curses.append(makeDescriptionId("curse", key).asTranslated)
                curses.append(" ($level)")

                ++curseCount
            }

            return curses
        } else {
            return "${WitcheryResurrected.MOD_ID}.curses.no_curses".asTranslated
        }
    }

    override fun LiteralArgumentBuilder<CommandSourceStack>.commandNode(
        context: CommandBuildContext,
        player: (CommandContext<CommandSourceStack>) -> Player
    ): LiteralArgumentBuilder<CommandSourceStack> = executes {
        val player = player(it)

        it.source.sendSuccess({ describe(player) }, true)

        1
    }
}
