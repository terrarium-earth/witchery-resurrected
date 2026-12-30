package net.msrandom.witchery.symbology

import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.state.BlockBehaviour
import net.msrandom.events.EventArgs
import net.msrandom.events.EventHandler
import net.msrandom.events.SimpleEventHandler
import net.msrandom.kotlinutils.registry.BlockContentRegistrar
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.RegistryRegistrar
import net.msrandom.witchery.MutablePlayerData
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.optionalAttachment
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcherySpellEffects
import net.msrandom.witchery.init.items.CREATIVE_MODE_TAB
import net.msrandom.witchery.network.WitcheryNetworkChannel.registerServerboundMessage
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.symbology.block.LumosBlock
import net.msrandom.witchery.symbology.item.MysticBranchHandler
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.msrandom.witchery.symbology.network.PacketSpellPrepared
import net.msrandom.witchery.symbology.spell.SpellSymbol
import net.msrandom.witchery.symbology.spell.SymbologySpellEffects
import net.msrandom.witchery.symbology.spell.TemperSpellEffect
import net.msrandom.witchery.util.getValue
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent
import java.util.*
import kotlin.jvm.optionals.getOrNull

@Mod(WitcherySymbology.MOD_ID)
class WitcherySymbology(bus: IEventBus) {
    init {
        REGISTRIES.initialize(bus)

        arrayOf(
            SymbologySpellEffects,
            SymbologyItems,
            attachmentTypeRegistrar,
            blockRegistrar,
            blockEntityRegistrar,
        ).forEach { it.initialize(bus) }

        SpellSymbol.REGISTRY

        MutablePlayerData.register(identifier("knowledge"), KnowledgePlayerData)

        bus.addListener(RegisterPayloadHandlersEvent::class.java) {
            it.registrar("1").registerServerboundMessage(PacketSpellPrepared.TYPE, PacketSpellPrepared.STREAM_CODEC)
        }

        bus.addListener(FMLCommonSetupEvent::class.java) {
            it.enqueueWork {
                SymbologyConfig.init()
            }
        }

        bus.addListener(RegisterDataMapTypesEvent::class.java) {
            it.register(TemperSpellEffect.HARDENED_FORM_DATA_MAP)
        }

        bus.addListener(BuildCreativeModeTabContentsEvent::class.java) {
            if (it.tab == CREATIVE_MODE_TAB) {
                for (item in SymbologyItems.entries) {
                    it.accept(item)
                }
            }
        }

        EntitySpellEffect.DEFLECT_SPELL_EVENT.subscribe { spell, args ->
            val effect = spell.effect
            val entity = args.source

            if (args.activeDeflection && effect != null && effect != SymbologySpellEffects.temper && entity is Player) {
                if (entity.mainHandItem.item == SymbologyItems.mysticBranch) {
                    args.deflect()
                    args.cancel()
                }
            }
        }
    }

    companion object {
        const val MODULE_ID = "symbology"
        const val MOD_ID = WitcheryResurrected.MOD_ID + "_" + MODULE_ID

        // TODO should be a tag
        val COLLECT_KNOWLEDGE_SPELLS_EVENT: EventHandler<Any?, CollectKnowledgeSpellsEventArgs> = SimpleEventHandler()

        var mysticBranchHandler = object : MysticBranchHandler {
            override fun draw() = clientError()
            override fun reset() = clientError()

            private fun clientError(): Nothing = throw NotImplementedError("Client-only function")
        }

        private val attachmentTypeRegistrar = ContentRegistrar(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID)
        private val blockRegistrar = BlockContentRegistrar(MOD_ID)
        private val blockEntityRegistrar = ContentRegistrar(Registries.BLOCK_ENTITY_TYPE, MOD_ID)

        @JvmField
        val REGISTRIES = RegistryRegistrar()

        @JvmStatic
        val preparedSpell = optionalAttachment<Player, SpellSymbol>(
            "prepared_spell",
            attachmentTypeRegistrar,
        )

        @JvmStatic
        val acquiredKnowledge = ExtendedDataType<Player, Set<SpellEffect>>(
            "acquired_knowledge",
            attachmentTypeRegistrar,
            emptySet(),
            NeoForgeExtraCodecs.setOf(SpellEffect.REGISTRY.byNameCodec()),
            ByteBufCodecs
                .registry(SpellEffect.REGISTRY.key())
                .apply(ByteBufCodecs.list())
                .map(List<SpellEffect>::toSet, Set<SpellEffect>::toList),
        )

        @JvmStatic
        val lumos by WitcheryBlocks.register("lumos", { LumosBlock(BlockBehaviour.Properties.of().noCollission().lightLevel { 14 }.strength(0f)) }, null, blockRegistrar)

        private val knowledgeSpells by lazy {
            val set = mutableSetOf<SpellEffect>(WitcherySpellEffects.rot)
            COLLECT_KNOWLEDGE_SPELLS_EVENT.accept(null, CollectKnowledgeSpellsEventArgs(set))
            set
        }

        val SpellEffect.requiresKnowledge get() = this in knowledgeSpells

        @JvmStatic
        fun identifier(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, name)

        @JvmStatic
        fun Player.popPreparedSpell() = preparedSpell[this].getOrNull()?.also {
            preparedSpell[this] = Optional.empty()
        }

        @JvmStatic
        fun Player.prepareSpell(symbol: SpellSymbol) {
            preparedSpell[this] = Optional.of(symbol)
        }

        @JvmStatic
        fun Player.acquireKnowledge(spell: SpellEffect) {
            acquiredKnowledge[this] = acquiredKnowledge[this] + spell
        }

        @JvmStatic
        fun Player.hasKnowledge(spell: SpellEffect) = spell in acquiredKnowledge[this]
    }

    class CollectKnowledgeSpellsEventArgs(private val spells: MutableCollection<SpellEffect>) : EventArgs() {
        fun addSpell(spell: SpellEffect) {
            spells.add(spell)
        }
    }
}
