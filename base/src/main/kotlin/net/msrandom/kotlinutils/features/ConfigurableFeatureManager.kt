package net.msrandom.kotlinutils.features

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackLocationInfo
import net.minecraft.server.packs.PackSelectionConfig
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.PathPackResources
import net.minecraft.server.packs.repository.BuiltInPackSource
import net.minecraft.server.packs.repository.KnownPack
import net.minecraft.server.packs.repository.Pack
import net.minecraft.server.packs.repository.PackSource
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModList
import net.neoforged.neoforge.event.AddPackFindersEvent
import net.neoforged.neoforge.internal.versions.neoforge.NeoForgeVersion
import org.apache.logging.log4j.LogManager
import java.util.*
import java.util.concurrent.ConcurrentHashMap

object ConfigurableFeatureManager {
    private val LOGGER = LogManager.getLogger()
    const val OPTIONAL_NAME_KEY = "pack.source.${WitcheryResurrected.MOD_ID}.optional"
    private val OPTIONAL_NAME: Component = Component.translatable(OPTIONAL_NAME_KEY)

    private val OPTIONAL_PACK_SOURCE = PackSource.create({
        Component.translatable("pack.nameAndSource", it, OPTIONAL_NAME).withStyle(ChatFormatting.GRAY)
    }, false)

    private val entries = ConcurrentHashMap<ResourceLocation, Pair<Boolean, () -> FeatureConfigEntry>>()

    fun register(id: ResourceLocation, builtin: Boolean, config: () -> FeatureConfigEntry) {
        entries[id] = builtin to config
    }

    fun nameKey(id: ResourceLocation) = makeDescriptionId("dataPack", id)
    fun descriptionKey(id: ResourceLocation) = "${nameKey(id)}.description"

    @SubscribeEvent
    fun addPacks(event: AddPackFindersEvent) {
        val packType = event.packType

        if (packType != PackType.SERVER_DATA) {
            return
        }

        for ((id, value) in entries) {
            val (builtin, entry) = value

            val configuration = entry()

            if (configuration == FeatureConfigEntry.Disabled) {
                continue
            }

            val name = nameKey(id).asTranslated
            val packLocation = id.withPrefix("${PackType.SERVER_DATA.directory}/${id.namespace}/datapacks/")

            val packSource = if (builtin) {
                PackSource.BUILT_IN
            } else {
                OPTIONAL_PACK_SOURCE
            }

            val modInfo = ModList.get()
                .getModContainerById(packLocation.namespace)
                .orElseThrow { IllegalArgumentException("Mod not found: ${packLocation.namespace}") }
                .getModInfo()

            val resourcePath = modInfo.owningFile.file.findResource(packLocation.path)

            val version = modInfo.version

            val id = "mod/$id"
            val alwaysActive = configuration == FeatureConfigEntry.Enabled

            val pack = Pack.readMetaAndCreate(
                PackLocationInfo(
                    id,
                    name,
                    packSource,
                    Optional.of(KnownPack(NeoForgeVersion.MOD_ID, id, version.toString()))
                ),
                BuiltInPackSource.fromName { PathPackResources(it, resourcePath) },
                packType,
                PackSelectionConfig(alwaysActive, Pack.Position.BOTTOM, false),
            )

            if (pack == null) {
                LOGGER.warn("Could not find pack: $packLocation")
            } else {
                event.addRepositorySource {
                    it.accept(pack)
                }
            }
        }
    }
    /*
        fun excludeDisabled(flags: FeatureFlagSet): FeatureFlagSet {
            var flags = flags
            val disabled = entries.filter { !it.value() }

            for (id in disabled.keys) {
                flags = flags.subtract(FeatureFlagSet.of(FeatureFlags.REGISTRY.getFlag(id)))
            }

            return flags
        }

        fun includeEnabled(flags: FeatureFlagSet): FeatureFlagSet {
            var flags = flags
            val enabled = entries.filter { it.value() }

            for (id in enabled.keys) {
                flags = flags.join(FeatureFlagSet.of(FeatureFlags.REGISTRY.getFlag(id)))
            }

            return flags
        }*/
}
