package net.msrandom.witchery.data.client

import net.minecraft.data.PackOutput
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.fml.ModContainer
import net.neoforged.neoforge.common.data.LanguageProvider

class WitcheryLanguageProvider(packOutput: PackOutput, private val modContainer: ModContainer) : LanguageProvider(packOutput, WitcheryResurrected.MOD_ID, "en_us") {
    override fun addTranslations() {
        addWitcheryTranslations(modContainer)
    }
}
