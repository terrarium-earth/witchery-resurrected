package net.msrandom.witchery.werewolves.traits

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.animal.WolfVariant
import net.minecraft.world.entity.animal.WolfVariants
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.init.currentForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.sendOverlayMessage
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import java.util.Optional

val RegistryAccess.defaultWolfVariant: Holder<WolfVariant>
    get() {
        val registry = registryOrThrow(Registries.WOLF_VARIANT)

        return registry.getHolder(WolfVariants.DEFAULT).or(registry::getAny).orElseThrow()
    }

val Player.werewolfVariant: Holder<WolfVariant>
    get() = WerewolvesDataExtensions.WEREWOLF_VARIANT[this].orElseGet {
        registryAccess().defaultWolfVariant
    }

class LycanthropyPlayerTrait : PlayerTrait() {
    override fun clearPerLevelData(player: Player) {
        WerewolvesDataExtensions.SHEEP_KILLS[player] = -1
        WerewolvesDataExtensions.HUNTSMAN_QUEST_STATE[player] = GenericQuestState.NOT_STATED
        WerewolvesDataExtensions.LEAP_KILLS[player] = -1
        WerewolvesDataExtensions.WOLVES_TAMED[player] = -1
        WerewolvesDataExtensions.HOWL_QUEST_STATE[player] = HowlQuestState.NotStarted
        WerewolvesDataExtensions.HOGLIN_KILLS[player] = -1
        WerewolvesDataExtensions.HUMAN_KILL_QUEST_STATE[player] = GenericQuestState.NOT_STATED
    }

    override fun infect(player: Player, trait: Holder<PlayerTrait>): Boolean {
        if (!super.infect(player, trait)) {
            return false
        }

        val variant = WolfVariants.getSpawnVariant(
            player.registryAccess(),
            player.level().getBiome(player.blockPosition()),
        )

        setInfectionState(player, variant)

        return true
    }

    fun infectWithVariant(player: Player, variant: Holder<WolfVariant>): Boolean {
        if (!super.infect(player, WerewolvesPlayerTraits.lycanthropy)) {
            return false
        }

        setInfectionState(player, variant)

        return true
    }

    override fun reset(player: Player, trait: Holder<PlayerTrait>) {
        super.reset(player, trait)

        if (player.currentForm?.`is`(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG) == true) {
            WitcheryDataExtensions.playerForm[player] = Optional.empty()
        }
    }

    private fun setInfectionState(player: Player, variant: Holder<WolfVariant>) {
        WerewolvesDataExtensions.WEREWOLF_VARIANT[player] = Optional.of(variant)

        player.sendOverlayMessage(
            "${WitcheryWerewolves.MOD_ID}.werewolf.infection".asTranslated.withStyle(ChatFormatting.DARK_PURPLE)
        )
    }
}
