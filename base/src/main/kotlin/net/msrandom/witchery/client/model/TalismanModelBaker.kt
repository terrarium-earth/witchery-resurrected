package net.msrandom.witchery.client.model

import com.google.common.collect.ImmutableMap
import com.mojang.datafixers.util.Either
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.block.model.*
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.client.resources.model.*
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.item.ItemCircleTalisman
import net.msrandom.witchery.rite.RitualCircle
import net.neoforged.neoforge.client.RenderTypeGroup
import org.joml.Vector3f
import java.util.function.Function

object TalismanModelBaker {
    private val BASE_TEXTURE = Material(
        TextureAtlas.LOCATION_BLOCKS,
        WitcheryResurrected.identifier("item/talisman/ring")
    )

    private val MODEL_GENERATOR = ItemModelGenerator()

    private val textures by lazy {
        buildMap {
            for ((key, block) in BuiltInRegistries.BLOCK.entrySet()) {
                if (block is BlockCircleGlyph) {
                    for ((_, name) in ItemCircleTalisman.sizeNames) {
                        val path = key.location().path

                        put(
                            name to path,
                            Material(
                                TextureAtlas.LOCATION_BLOCKS,
                                ResourceLocation.fromNamespaceAndPath(
                                    key.location().namespace,
                                    "item/talisman/$name/$path"
                                )
                            )
                        )
                    }
                }
            }
        }
    }

    fun bake(
        spriteGetter: Function<Material, TextureAtlasSprite>,
        state: ModelState,
        circles: List<RitualCircle> = emptyList(),
    ): BakedModel? {
        val baseSprite = spriteGetter.apply(BASE_TEXTURE)
        val baseMaterial = Either.left<Material, String>(BASE_TEXTURE)
        val materials = hashMapOf("layer0" to baseMaterial)

        var tint = 1

        for (circle in circles) {
            val key = BuiltInRegistries.BLOCK.getKey(circle.glyph)

            ItemCircleTalisman.sizeNames[circle.size]?.let {
                val name = "layer$tint"

                ++tint

                val material = textures[it to key.path]

                if (material != null) {
                    materials[name] = Either.left(material)
                }
            }
        }

        val transform = ItemTransform(Vector3f(), Vector3f(0.0f, 0.125f, 0.0f), Vector3f(0.5f))
        val firstPersonTransform = ItemTransform(Vector3f(), Vector3f(0.0f, 0.05f, 0.0f), Vector3f(0.5f))

        val blockModel = BlockModel(
            null,
            emptyList(),
            materials,
            false,
            BlockModel.GuiLight.FRONT,
            ItemTransforms(
                transform,
                transform,
                firstPersonTransform,
                firstPersonTransform,
                ItemTransform.NO_TRANSFORM,
                ItemTransform.NO_TRANSFORM,
                transform,
                ItemTransform.NO_TRANSFORM,
                ImmutableMap.of(),
            ),
            emptyList(),
        )

        val generatedModel = MODEL_GENERATOR.generateBlockModel(spriteGetter, blockModel)

        val builder = SimpleBakedModel
            .Builder(generatedModel, Overrides(state, spriteGetter), true)
            .particle(baseSprite)

        for (element in generatedModel.elements) {
            for (direction in element.faces.keys) {
                val face = element.faces[direction] as BlockElementFace
                var currentEntry: Either<Material, String> = Either.right(face.texture)
                var material: Material? = null

                while (material == null) {
                    if (currentEntry.left().isPresent) {
                        material = currentEntry.left().get()
                        continue
                    }

                    currentEntry = blockModel.textureMap.getValue(currentEntry.right().get())
                }

                val sprite = spriteGetter.apply(material)
                if (face.cullForDirection() == null) {
                    builder.addUnculledFace(
                        BlockModel.bakeFace(
                            element,
                            face,
                            sprite,
                            direction,
                            state,
                        )
                    )
                } else {
                    builder.addCulledFace(
                        Direction.rotate(state.rotation.matrix, face.cullForDirection()),
                        BlockModel.bakeFace(element, face, sprite, direction, state)
                    )
                }
            }
        }

        return builder.build(RenderTypeGroup.EMPTY)
    }

    private class Overrides(
        private val state: ModelState,
        private val spriteGetter: Function<Material, TextureAtlasSprite>,
    ) : ItemOverrides() {
        private val cache = Int2ObjectOpenHashMap<BakedModel>()

        private fun hashCircles(circles: List<RitualCircle>): Int {
            var hash = 0

            for (circle in circles) {
                hash = 31 * hash + (circle.size + 1) * 2
                hash = 31 * hash + circle.glyph.hashCode()
            }

            return hash
        }

        override fun resolve(
            originalModel: BakedModel,
            stack: ItemStack,
            world: ClientLevel?,
            entity: LivingEntity?,
            seed: Int,
        ): BakedModel {
            val circles = stack.getOrDefault(WitcheryComponents.circles, emptyList())

            if (circles.isEmpty()) {
                return originalModel
            }

            val hash = hashCircles(circles)

            if (cache.containsKey(hash)) {
                return cache[hash]
            }

            val circleView = circles.toMutableList()

            // Avoid z-fighting by removing layers which would overlap
            var hasSmall = false
            var mediumCircle: RitualCircle? = null

            val iterator = circleView.iterator()
            while (iterator.hasNext()) {
                val circle = iterator.next()
                if (circle.size == RitualCircle.RITUAL_SMALL) {
                    hasSmall = true
                } else if (hasSmall) {
                    if (circle.size == RitualCircle.RITUAL_MEDIUM && iterator.hasNext()) {
                        iterator.remove()
                        val next = iterator.next()
                        mediumCircle = RitualCircle.ritualMedium(next.glyph)
                        iterator.remove()
                    } else if (circle.size == RitualCircle.RITUAL_BIG) {
                        mediumCircle = RitualCircle.ritualBig(circle.glyph)
                    }
                } else if (circle.size == RitualCircle.RITUAL_MEDIUM && iterator.hasNext()) {
                    iterator.remove()
                }
            }

            mediumCircle?.let(circleView::add)

            val model = bake(spriteGetter, state, circleView)!!
            cache[hash] = model
            return model
        }
    }
}
