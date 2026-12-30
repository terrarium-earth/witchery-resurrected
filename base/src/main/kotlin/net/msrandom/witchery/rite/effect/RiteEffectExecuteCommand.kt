package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.commands.CommandSource
import net.minecraft.commands.CommandSourceStack
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Unit
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.util.asComponent

class RiteEffectExecuteCommand(private val command: String) : SimpleRiteEffect() {
    override val type get() = WitcheryRiteEffectTypes.command

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        val server = (level as ServerLevel).server

        var failed = false

        val sourceStack = object : CommandSourceStack(
            CommandSource.NULL,
            Vec3.atBottomCenterOf(pos),
            Vec2.ZERO,
            level,
            2,
            "Ritual",
            "Ritual".asComponent,
            server,
            null,
        ) {
            override fun sendFailure(message: Component) {
                super.sendFailure(message)

                failed = true
            }
        }

        server.commands.performPrefixedCommand(sourceStack, command)

        return if (failed) {
            RiteStep.Result.Complete
        } else {
            RiteStep.Result.Abort
        }
    }

    companion object {
        @JvmField
        val CODEC: MapCodec<RiteEffectExecuteCommand> = Codec.STRING.fieldOf("command").xmap(::RiteEffectExecuteCommand, RiteEffectExecuteCommand::command)
    }
}
