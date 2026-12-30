package net.msrandom.witchery.werewolves.block

import com.mojang.authlib.properties.Property
import com.mojang.authlib.properties.PropertyMap
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.animal.Wolf
import net.minecraft.world.entity.animal.WolfVariant
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ResolvableProfile
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.msrandom.witchery.werewolves.traits.defaultWolfVariant
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class ApplyWolfHeadProperties(
    predicates: List<LootItemCondition>,
    private val wolf: LootContext.EntityTarget,
) : LootItemConditionalFunction(predicates) {
    override fun getReferencedContextParams() = setOf(wolf.param)

    override fun getType() = TYPE

    override fun run(
        stack: ItemStack,
        context: LootContext,
    ): ItemStack {
        val entity = context.getParamOrNull(wolf.param) ?: return stack

        if (entity !is Wolf) {
            return stack
        }

        return stack.copy().apply {
            set(DataComponents.PROFILE, encode(entity.variant, entity.isTame))
        }
    }

    companion object {
        private const val VARIANT_KEY = "wolf_variant"
        private const val TAME_KEY = "wolf_tame"

        private val CODEC = RecordCodecBuilder.mapCodec {
            commonFields(it)
                .and(LootContext.EntityTarget.CODEC.fieldOf("wolf").forGetter(ApplyWolfHeadProperties::wolf))
                .apply(it, ::ApplyWolfHeadProperties)
        }

        @JvmField
        val TYPE = LootItemFunctionType(CODEC)

        fun encode(variant: Holder<WolfVariant>, tame: Boolean) = ResolvableProfile(
            Optional.empty(),
            Optional.empty(),
            PropertyMap().apply {
                put(VARIANT_KEY, Property(VARIANT_KEY, variant.key!!.location().toString()))

                if (tame) {
                    put(TAME_KEY, Property(TAME_KEY, true.toString()))
                }
            },
        )

        fun selectTexture(registryAccess: RegistryAccess, profile: ResolvableProfile?): ResourceLocation {
            val tame = profile?.properties()?.containsKey(TAME_KEY) ?: false
            val registry = registryAccess.registryOrThrow(Registries.WOLF_VARIANT)

            val variant = profile
                ?.properties()
                ?.get(VARIANT_KEY)
                ?.firstOrNull()
                ?.value()
                ?.let(ResourceLocation::tryParse)
                ?.let(registry::getHolder)
                ?.getOrNull()
                ?: registryAccess.defaultWolfVariant

            return if (tame) {
                variant.value().tameTexture()
            } else {
                variant.value().wildTexture()
            }
        }
    }
}
