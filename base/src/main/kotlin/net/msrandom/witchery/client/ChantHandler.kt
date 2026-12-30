package net.msrandom.witchery.client

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.language.I18n
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.common.Chant
import net.msrandom.witchery.util.makeDescriptionId
import net.neoforged.neoforge.server.command.CommandUtils
import java.util.concurrent.CompletableFuture

private val ResourceLocation.chantDescriptionId get() = makeDescriptionId("chant", this)

const val UNKNOWN_CHANT_KEY = "commands.${WitcheryResurrected.MOD_ID}.arguments.chant.unknown"

private val UNKNOWN_CHANT = SimpleCommandExceptionType(CommandUtils.makeTranslatableWithFallback(UNKNOWN_CHANT_KEY))

fun String.sanitizeChant() = lowercase()
    .replace("'", "")
    .replace(",", "")
    .trim()

fun ResourceLocation.chantMessage(): String = I18n.get(chantDescriptionId)

fun chantMatches(id: ResourceLocation, message: String) =
    message.sanitizeChant().startsWith(id.chantMessage().sanitizeChant())

object ChantArgumentType : ArgumentType<Chant> {
    override fun parse(reader: StringReader): Chant {
        val message = reader.remaining

        reader.cursor = reader.totalLength

        for ((key, chant) in Chant.REGISTRY.entrySet()) {
            if (!chantMatches(key.location(), message)) {
                continue
            }

            if (!chant.canExecute(Minecraft.getInstance().player!!)) {
                throw UNKNOWN_CHANT.createWithContext(reader)
            }

            return chant
        }

        throw UNKNOWN_CHANT.createWithContext(reader)
    }

    override fun toString() = "chant()"

    override fun <S : Any> listSuggestions(
        context: CommandContext<S>,
        builder: SuggestionsBuilder,
    ): CompletableFuture<Suggestions> {
        val chantText = builder.remaining.sanitizeChant()

        for ((id, chant) in Chant.REGISTRY.entrySet()) {
            val chantMessage = id.location().chantMessage()

            if (chantMessage.sanitizeChant().startsWith(chantText) && chant.canExecute(Minecraft.getInstance().player!!)) {
                builder.suggest(chantMessage)
            }
        }

        return builder.buildFuture()
    }

    override fun getExamples() = emptyList<String>()
}
