package net.msrandom.witchery.init

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected

object WitcherySounds : ContentRegistrar<SoundEvent>(Registries.SOUND_EVENT, WitcheryResurrected.MOD_ID) {
    @JvmField
    val BLOCK_MIRROR_SPLASH = create("block.mirror.splash")

    @JvmField
    val ENTITY_HUNTER_COMING = create("entity.hunter.coming")

    @JvmField
    val ENTITY_BABA_DEATH = create("entity.baba_yaga.death")

    @JvmField
    val ENTITY_BABA_AMBIENT = create("entity.baba_yaga.ambient")

    @JvmField
    val ITEM_CROSSBOW_CLICK = create("item.crossbow.click")

    @JvmField
    val ITEM_CROSSBOW_WINDUP = create("item.crossbow.windup")

    @JvmField
    val ENTITY_SPECTRE_HURT = create("entity.spectre.hurt")

    @JvmField
    val ENTITY_SPECTRE_AMBIENT = create("entity.spectre.ambient")

    @JvmField
    val ENTITY_IMP_LAUGH = create("entity.imp.laugh")

    @JvmField
    val ITEM_CHALK_USE = create("item.chalk.use")

    @JvmField
    val ENTITY_PLAYER_REVEALED = create("entity.player.revealed")

    @JvmField
    val ENTITY_PLAYER_DISGUISED = create("entity.player.disguised")

    @JvmField
    val ENTITY_IMP_GOODBYE = create("entity.imp.goodbye")

    @JvmField
    val BLOCK_DEMONHEART_BEAT = create("block.demon_heart.beat")

    @JvmField
    val BLOCK_CAULDRON_BLOP = create("block.cauldron.blop")

    @JvmField
    val ENTITY_GOBLIN_YES = create("entity.goblin.yes")

    @JvmField
    val ENTITY_GOBLIN_NO = create("entity.goblin.no")

    @JvmField
    val ENTITY_GOBLIN_HAGGLE = create("entity.goblin.haggle")

    @JvmField
    val ENTITY_GOBLIN_AMBIENT = create("entity.goblin.ambient")

    @JvmField
    val ENTITY_GOBLIN_HURT = create("entity.goblin.hurt")

    @JvmField
    val ENTITY_GOBLIN_DEATH = create("entity.goblin.death")

    @JvmField
    val ENTITY_IMP_HURT = create("entity.imp.hurt")

    @JvmField
    val ENTITY_IMP_DEATH = create("entity.imp.death")

    @JvmField
    val ENTITY_GOBLIN_GULG_AMBIENT = create("entity.goblin_gulg.ambient")

    @JvmField
    val ENTITY_TREEFYD_AMBIENT = create("entity.treefyd.ambient")

    @JvmField
    val ENTITY_SPECTRE_DEATH = create("entity.spectre.death")

    @JvmField
    val ENTITY_TORMENT_LAUGH = create("entity.torment.laugh")

    @JvmField
    val ENTITY_TORMENT_HURT = create("entity.torment.hurt")

    @JvmField
    val ENTITY_TORMENT_DEATH = create("entity.torment.death")

    @JvmField
    val ENTITY_GOBLIN_MOG_AMBIENT = create("entity.goblin_mog.ambient")

    @JvmField
    val ENTITY_BANSHEE_SCREAM = create("entity.banshee.scream")

    @JvmField
    val GENERIC_FAILURE = create("generic.failure")

    private fun create(name: String): Holder<SoundEvent> {
        val id = WitcheryResurrected.identifier(name)

        return register(name) { SoundEvent.createVariableRangeEvent(id) }
    }
}
