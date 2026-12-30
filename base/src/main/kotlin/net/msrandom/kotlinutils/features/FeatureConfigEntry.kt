package net.msrandom.kotlinutils.features

import com.mojang.serialization.Codec
import net.minecraft.util.StringRepresentable

enum class FeatureConfigEntry(private val serialized: String) : StringRepresentable {
    Default("default"),
    Enabled("enabled"),
    Disabled("disabled"),
    ;

    override fun getSerializedName() = serialized

    companion object {
        @JvmField
        val CODEC: Codec<FeatureConfigEntry> = StringRepresentable.fromValues(entries::toTypedArray)
    }
}
