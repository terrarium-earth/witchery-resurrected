package net.msrandom.witchery.dreams.client

import com.google.common.graph.GraphBuilder
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.DimensionSpecialEffects
import net.minecraft.client.renderer.LightTexture
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.dimension.BuiltinDimensionTypes
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.dreams.DreamsDataExtensions
import net.msrandom.witchery.dreams.NightmareType
import net.msrandom.witchery.dreams.clientNightmareTimeOfDay
import net.msrandom.witchery.dreams.localizedNightmareTimeOfDay
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.util.div
import net.neoforged.fml.loading.toposort.TopologicalSort
import net.neoforged.neoforge.client.DimensionSpecialEffectsManager
import org.joml.Matrix3d
import org.joml.Matrix3f
import org.joml.Matrix4f
import org.joml.Vector3f

class SpiritWorldSpecialEffects : DimensionSpecialEffects(
    OverworldEffects.CLOUD_LEVEL.toFloat(),
    true,
    SkyType.NORMAL,
    false,
    false,
) {
    private val fallbackOverworldEffects by lazy(LazyThreadSafetyMode.NONE, ::OverworldEffects)

    private fun overworldEffects(): DimensionSpecialEffects {
        val registryAccess = Minecraft.getInstance().level!!.registryAccess()
        val dimensionTypes = registryAccess.registryOrThrow(Registries.DIMENSION_TYPE)

        // TODO Maybe send the overworld resourcekey from the server via the actual dimension. That'd allow overworlds with a different dimension type to work as expected
        val effectsLocation = dimensionTypes.get(BuiltinDimensionTypes.OVERWORLD)
            ?.effectsLocation()
            ?: BuiltinDimensionTypes.OVERWORLD_EFFECTS

        return DimensionSpecialEffectsManager.getForType(effectsLocation) ?: fallbackOverworldEffects
    }

    // TODO (release) ClientLevelData::getHorizonHeight = level.getMinBuildHeight()
    // TODO (release) ClientLevelData::getClearColorScale = 1.0

    override fun getSunriseColor(timeOfDay: Float, partialTicks: Float) = overworldEffects().getSunriseColor(timeOfDay, partialTicks)

    override fun getCloudHeight() = overworldEffects().cloudHeight
    override fun hasGround() = overworldEffects().hasGround()
    override fun skyType(): SkyType = overworldEffects().skyType()
    override fun forceBrightLightmap() = overworldEffects().forceBrightLightmap()
    override fun constantAmbientLight() = overworldEffects().constantAmbientLight()

    override fun renderClouds(
        level: ClientLevel,
        ticks: Int,
        partialTick: Float,
        poseStack: PoseStack,
        camX: Double,
        camY: Double,
        camZ: Double,
        modelViewMatrix: Matrix4f,
        projectionMatrix: Matrix4f,
    ) = true

    override fun renderSky(
        level: ClientLevel,
        ticks: Int,
        partialTick: Float,
        modelViewMatrix: Matrix4f,
        camera: Camera,
        projectionMatrix: Matrix4f,
        isFoggy: Boolean,
        setupFog: Runnable,
    ) = overworldEffects().renderSky(level, ticks, partialTick, modelViewMatrix, camera, projectionMatrix, isFoggy, setupFog)

    override fun renderSnowAndRain(
        level: ClientLevel,
        ticks: Int,
        partialTick: Float,
        lightTexture: LightTexture,
        camX: Double,
        camY: Double,
        camZ: Double,
    ) = overworldEffects().renderSnowAndRain(level, ticks, partialTick, lightTexture, camX, camY, camZ)

    override fun tickRain(level: ClientLevel, ticks: Int, camera: Camera) =
        overworldEffects().tickRain(level, ticks, camera)

    override fun getBrightnessDependentFogColor(biomeFogColor: Vec3, brightness: Float): Vec3 {
        val minecraft = Minecraft.getInstance()
        val partialTick = minecraft.timer.getGameTimeDeltaPartialTick(false)
        val level = minecraft.level!!
        val cameraPos = minecraft.gameRenderer.mainCamera.position
        val player = minecraft.player!!

        val brightnessFactor = Vec3(brightness.toDouble(), brightness.toDouble(), brightness.toDouble())
            .multiply(0.94, 0.94, 0.91)
            .add(RED_GREEN_ADDED_MULTIPLIER, RED_GREEN_ADDED_MULTIPLIER, BLUE_ADDED_MULTIPLIER)

        val baseColor = overworldEffects().getBrightnessDependentFogColor(biomeFogColor, brightness)

        val color = baseColor / brightnessFactor

        val nightmareTypes = DreamsDataExtensions.NIGHTMARE_TYPES[player]

        val matrices = if (nightmareTypes.isEmpty()) {
            val scale = level.clientNightmareTimeOfDay(player, cameraPos, partialTick)

            sequenceOf(scaleColorMatrix(DreamFogColorMatrixReloader.colorMatrix(), scale))
        } else {
            val sortingGraph = GraphBuilder.directed().build<Holder<NightmareType>>()

            for (holder in nightmareTypes) {
                sortingGraph.addNode(holder)

                holder.value().sortColorAfter.ifPresent {
                    sortingGraph.putEdge(it, holder)
                }

                holder.value().sortColorBefore.ifPresent {
                    sortingGraph.putEdge(holder, it)
                }
            }

            val sortedNightmareTypes = TopologicalSort.topologicalSort(sortingGraph, null)

            val nightmareColorMatrices = sortedNightmareTypes
                .asSequence()
                .filter(nightmareTypes::contains)
                .map { it.value().colorMatrix }

            sequenceOf(DreamFogColorMatrixReloader.colorMatrix()) + nightmareColorMatrices
        }

        var resolvedColor = color

        for (matrix in matrices) {
            resolvedColor = Vec3(resolvedColor.toVector3f().mul(matrix))
        }

        resolvedColor = resolvedColor.multiply(brightnessFactor)

        return Vec3(
            resolvedColor.x().coerceIn(0.0, 1.0),
            resolvedColor.y().coerceIn(0.0, 1.0),
            resolvedColor.z().coerceIn(0.0, 1.0),
        )
    }

    override fun isFoggyAt(cameraX: Int, cameraY: Int) = overworldEffects().isFoggyAt(cameraX, cameraY)

    companion object {
        const val RED_GREEN_ADDED_MULTIPLIER = 0.06
        const val BLUE_ADDED_MULTIPLIER = 0.09

        fun scaleColorMatrix(source: Matrix3d, scale: Float): Matrix3d {
            fun scaleScalar(value: Double) = value * scale
            fun scaleUnit(unit: Double) = scaleScalar(unit - 1) + 1

            return Matrix3d(
                scaleUnit(source.m00()), scaleScalar(source.m01()), scaleScalar(source.m02()),
                scaleScalar(source.m10()), scaleUnit(source.m11()), scaleScalar(source.m12()),
                scaleScalar(source.m20()), scaleScalar(source.m21()), scaleUnit(source.m22()),
            )
        }
    }
}
