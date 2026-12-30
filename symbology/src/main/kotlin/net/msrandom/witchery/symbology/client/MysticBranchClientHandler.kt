package net.msrandom.witchery.symbology.client

import net.msrandom.witchery.symbology.WitcherySymbology
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.*
import net.minecraft.Util
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.core.Direction
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.symbology.SymbologyConfig
import net.msrandom.witchery.symbology.item.MysticBranchHandler
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.msrandom.witchery.symbology.network.PacketSpellPrepared
import net.msrandom.witchery.symbology.spell.BranchStroke
import net.msrandom.witchery.symbology.spell.SpellSymbol
import net.msrandom.witchery.symbology.spell.StrokeArray
import net.msrandom.witchery.util.lerp
import org.joml.Matrix4f
import org.joml.Vector2f
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.*

// Reference: around crosshair, all directions besides the one being drawn get shrunk as its drawn
// Cells: points with 4 possible directions flagged on them, a line is drawn from the edge of the cell in each direction to the center
// Ghost: a special cell that predicts the "inferred" directions that will be created after a cell is added
// For lerping:
//   The line currently being drawn should simply be lerped across its points
//   The ghost should be rotated to match the direction of its new for, and the directions that don't match should shrink
object MysticBranchClientHandler : MysticBranchHandler {
    val LAYER_ID = WitcherySymbology.identifier("mystic_branch")

    private const val HALF_VERTEX_COUNT = 16
    private const val HALF_PI = Mth.PI / 2f

    private const val REFERENCE_COLOR = 0x5400ff
    private const val STANDARD_GHOST_STROKE_COLOR = 0x5400ff
    private const val INTERSECTION_GHOST_STROKE_COLOR = 0xff7554
    private const val FINALIZED_STROKE_COLOR = 0x540075
    private const val DIRECTIONAL_ARROW_COLOR = 0x540075

    private const val STROKE_THRESHOLD = 7f
    private const val STROKE_LENGTH = 32
    private const val STROKE_RADIUS = 3f
    private const val DIRECTION_ARROW_LENGTH = 12

    private var currentEffect: SpellSymbol? = null
    private var spellPreparedTime = 0L
    private var pitch = 0f
    private var yaw = 0f
    private val currentStrokes = mutableListOf<BranchStroke>()
    private var pointedStroke: BranchStroke? = null
    private var lastPointedStroke: BranchStroke? = null
    private var strokeChangeTime = 0L

    private var start: Point? = null
    private var last: Point? = null

    fun distanceFromCenter(t: Float): Float {
        return Mth.sin(t + (Mth.sin(t + 1) * 0.75f + 0.5f) + 0.6f) + 1.2f
    }

    private fun blit(
        buffer: VertexConsumer,
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        pose: Matrix4f,
        t: Float,
        color: Int,
        alpha: Int = 255,
        reverse: Boolean,
    ) {
        val perpendicular = atan2(endY - startY, endX - startX) + Mth.HALF_PI
        val xDir = cos(perpendicular)
        val yDir = sin(perpendicular)

        val color = FastColor.ARGB32.color(alpha, color)

        repeat(HALF_VERTEX_COUNT * 2) {
            val t = it / (HALF_VERTEX_COUNT * 2f - 1)
            val distance = distanceFromCenter(t)
            val x = lerp(startX, endX, t)
            val y = lerp(startY, endY, t)

            quadStrip(
                it,
                HALF_VERTEX_COUNT * 2,
                {
                    buffer.addVertex(
                        pose,
                        x - xDir * distance,
                        y - yDir * distance,
                        0f,
                    ).setColor(color)
                },
                {
                    buffer.addVertex(
                        pose,
                        x + xDir * distance,
                        y + yDir * distance,
                        0f,
                    ).setColor(color)
                },
            )
        }
    }

    private fun triangle(
        buffer: VertexConsumer,
        ax: Float,
        ay: Float,
        bx: Float,
        by: Float,
        cx: Float,
        cy: Float,
        pose: Matrix4f,
        color: Int,
    ) {
        buffer
            .addVertex(pose, cx, cy, 0f)
            // .setUv(0f, 0f)
            .setColor(FastColor.ARGB32.color(255, color))

        buffer
            .addVertex(pose, bx, by, 0f)
            // .setUv(1f, 0f)
            .setColor(FastColor.ARGB32.color(255, color))

        buffer
            .addVertex(pose, ax, ay, 0f)
            // .setUv(1f, 1f)
            .setColor(FastColor.ARGB32.color(255, color))
    }

    fun renderReference(
        poseStack: PoseStack,
        vertexConsumer: VertexConsumer,
        x: Float,
        y: Float,
        up: Float,
        down: Float,
        left: Float,
        right: Float,
    ) {
        if (up <= 0f && down <= 0f && left <= 0f && right <= 0f) {
            return
        }

        val alpha = 32

        if (up > 0f) {
            blit(
                vertexConsumer,
                x,
                y,
                x,
                y - STROKE_LENGTH * up,
                poseStack.last().pose(),
                1f,
                REFERENCE_COLOR,
                alpha = alpha,
                reverse = true,
            )
        }

        if (down > 0f) {
            blit(
                vertexConsumer,
                x,
                y,
                x,
                y + STROKE_LENGTH * down,
                poseStack.last().pose(),
                1f,
                REFERENCE_COLOR,
                alpha = alpha,
                reverse = false,
            )
        }

        if (right > 0f) {
            blit(
                vertexConsumer,
                x,
                y,
                x + STROKE_LENGTH * right,
                y,
                poseStack.last().pose(),
                1f,
                REFERENCE_COLOR,
                alpha = alpha,
                reverse = false,
            )
        }

        if (left > 0f) {
            blit(
                vertexConsumer,
                x,
                y,
                x - STROKE_LENGTH * left,
                y,
                poseStack.last().pose(),
                1f,
                REFERENCE_COLOR,
                alpha = alpha,
                reverse = false,
            )
        }
    }

    fun renderCell(
        poseStack: PoseStack,
        vertexConsumer: VertexConsumer,
        x: Float,
        y: Float,
        flipped: BranchStroke,
        up: Boolean,
        down: Boolean,
        left: Boolean,
        right: Boolean,
        color: Int,
        directions: EnumSet<BranchStroke>,
    ) {
        if (up) {
            blit(
                vertexConsumer,
                x,
                y - STROKE_LENGTH * 0.5f,
                x,
                y,
                poseStack.last().pose(),
                1f,
                color,
                reverse = flipped == BranchStroke.UP,
            )
        }

        if (down) {
            blit(
                vertexConsumer,
                x,
                y,
                x,
                y + STROKE_LENGTH * 0.5f,
                poseStack.last().pose(),
                1f,
                color,
                reverse = flipped == BranchStroke.DOWN,
            )
        }

        if (right) {
            blit(
                vertexConsumer,
                x,
                y,
                x + STROKE_LENGTH * 0.5f,
                y,
                poseStack.last().pose(),
                1f,
                color,
                reverse = flipped == BranchStroke.RIGHT,
            )
        }

        if (left) {
            blit(
                vertexConsumer,
                x - STROKE_LENGTH * 0.5f,
                y,
                x,
                y,
                poseStack.last().pose(),
                1f,
                color,
                reverse = flipped == BranchStroke.LEFT,
            )
        }

        return

        if (directions.isEmpty()) {
            return
        }

        val buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)

        if (BranchStroke.UP in directions) {
            triangle(
                buffer,
                x - DIRECTION_ARROW_LENGTH * 0.5f,
                y + DIRECTION_ARROW_LENGTH * 0.5f,
                x,
                y - DIRECTION_ARROW_LENGTH * 0.5f,
                x + DIRECTION_ARROW_LENGTH * 0.5f,
                y + DIRECTION_ARROW_LENGTH * 0.5f,
                poseStack.last().pose(),
                DIRECTIONAL_ARROW_COLOR,
            )
        }

        if (BranchStroke.DOWN in directions) {
            triangle(
                buffer,
                x,
                y + DIRECTION_ARROW_LENGTH * 0.5f,
                x - DIRECTION_ARROW_LENGTH * 0.5f,
                y - DIRECTION_ARROW_LENGTH * 0.5f,
                x + DIRECTION_ARROW_LENGTH * 0.5f,
                y - DIRECTION_ARROW_LENGTH * 0.5f,
                poseStack.last().pose(),
                DIRECTIONAL_ARROW_COLOR,
            )
        }

        if (BranchStroke.RIGHT in directions) {
            triangle(
                buffer,
                x - DIRECTION_ARROW_LENGTH * 0.5f,
                y - DIRECTION_ARROW_LENGTH * 0.5f,
                x + DIRECTION_ARROW_LENGTH * 0.5f,
                y,
                x - DIRECTION_ARROW_LENGTH * 0.5f,
                y + DIRECTION_ARROW_LENGTH * 0.5f,
                poseStack.last().pose(),
                DIRECTIONAL_ARROW_COLOR,
            )
        }

        if (BranchStroke.LEFT in directions) {
            triangle(
                buffer,
                x + DIRECTION_ARROW_LENGTH * 0.5f,
                y - DIRECTION_ARROW_LENGTH * 0.5f,
                x + DIRECTION_ARROW_LENGTH * 0.5f,
                y + DIRECTION_ARROW_LENGTH * 0.5f,
                x - DIRECTION_ARROW_LENGTH * 0.5f,
                y,
                poseStack.last().pose(),
                DIRECTIONAL_ARROW_COLOR,
            )
        }

        BufferUploader.drawWithShader(buffer.buildOrThrow())
    }

    override fun draw() {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.player!!
        val level = minecraft.level!!

        val yawDiff = yaw - entity.yHeadRot
        val pitchDiff = pitch - entity.xRot

        if (currentEffect != null || currentStrokes.size > SymbologyConfig.maxBranchStrokes) {
            return
        }

        if (start == null) {
            start = Point(
                null,
                mutableListOf(),
                0f,
                0f,
                0f,
                0f,
                0,
                Point.Type.Drawn,
            )

            last = Point(
                start!!,
                mutableListOf(),
                0f,
                0f,
                0f,
                0f,
                0,
                Point.Type.Drawing,
            )

            start!!.next.add(last!!)
        }

        val stroke = BranchStroke.byAngle(pitchDiff, yawDiff) ?: return

        val enoughMovement = if (stroke.axis == Direction.Axis.Y) {
            abs(pitchDiff) > STROKE_THRESHOLD
        } else {
            abs(yawDiff) > STROKE_THRESHOLD
        }

        if (!enoughMovement) {
            return
        }

        currentStrokes.add(stroke)

        val previous = last!!

        previous.type = Point.Type.Drawn
        previous.x = stroke.x.toFloat()
        previous.y = stroke.y.toFloat()

        last = Point(
            previous,
            mutableListOf(),
            0f,
            0f,
            0f,
            0f,
            0,
            Point.Type.Drawing,
        )

        previous.next.add(last!!)

        pitch = entity.xRot
        yaw = entity.yHeadRot

        val strokes = StrokeArray(currentStrokes)

        val effect =
            SpellSymbol.getEffect(level.registryAccess().registryOrThrow(SpellSymbol.REGISTRY), strokes) ?: return

        // TODO Inverse control here
        //  The server knows everything that it needs to know to get what spell is being prepared.
        //  so instead of the client telling the server what spell is prepared, the server should check and prepare the spell, while the client only uses its value for rendering
        //   (with confirmation from the server if it turns out to be wrong)
        sendToServer(PacketSpellPrepared(strokes))

        currentEffect = effect
        spellPreparedTime = Util.getMillis()

        pitch = entity.xRot
        yaw = entity.yHeadRot
    }

    override fun reset() {
        val entity = Minecraft.getInstance().player!!

        last = null
        start = null
        currentStrokes.clear()
        currentEffect = null
        spellPreparedTime = 0L

        pitch = entity.xRot
        yaw = entity.yHeadRot

        pointedStroke = null
        lastPointedStroke = null
        strokeChangeTime = 0L
    }

    private fun initializeGlState() {
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE)
        RenderSystem.enableBlend()
        // RenderSystem.setShader(WitcheryShaderReloader::mysticBranchLinesShader)
        RenderSystem.setShader(GameRenderer::getPositionColorShader)
        RenderSystem.disableCull()
    }

    private fun revertGlState() {
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA)
        RenderSystem.disableBlend()
        RenderSystem.enableCull()
    }

    fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player

        if (player == null || player.isSpectator) {
            return
        }

        if (player.useItem.item != SymbologyItems.mysticBranch) {
            return
        }

        val delta = deltaTracker.getGameTimeDeltaPartialTick(false)

        val effect = currentEffect

        guiGraphics.pose().pushPose()
        guiGraphics.pose().translate(guiGraphics.guiWidth() / 2.0, guiGraphics.guiHeight() / 2.0, 0.0)

        val yaw = lerp(player.yHeadRotO, player.yHeadRot, delta)
        val pitch = lerp(player.xRotO, player.xRot, delta)
        val yawDiff = (this.yaw - yaw)
        val pitchDiff = (this.pitch - pitch)
        initializeGlState()
        guiGraphics.pose().pushPose()
        val buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR)

        last!!.x = yawDiff.coerceAtMost(STROKE_THRESHOLD) / STROKE_THRESHOLD
        last!!.y = pitchDiff.coerceAtMost(STROKE_THRESHOLD) / STROKE_THRESHOLD

        render(buffer, guiGraphics.pose(), start!!)
        guiGraphics.pose().popPose()
        buffer.build()?.let(BufferUploader::drawWithShader)
        revertGlState()
        guiGraphics.pose().popPose()
        return

        if (effect == null) {
            renderBranchLines(guiGraphics.pose(), buffer, yawDiff, pitchDiff, FINALIZED_STROKE_COLOR, 0f)
            guiGraphics.pose().popPose()
            BufferUploader.drawWithShader(buffer.buildOrThrow())
            revertGlState()
        } else {
            val color = if (effect.result is ProjectileSpellEffect) {
                effect.result.color
            } else if (effect.result.isCurse) {
                0xFF0000
            } else {
                0x00FF00
            }

            val spellPreparedTime = (Util.getMillis() - spellPreparedTime) * 0.02f

            renderBranchLines(guiGraphics.pose(), buffer, yawDiff, pitchDiff, color, spellPreparedTime)
            guiGraphics.pose().popPose()
            BufferUploader.drawWithShader(buffer.buildOrThrow())
            revertGlState()

            val text = effect.result.description

            guiGraphics.drawString(
                minecraft.font,
                text,
                minecraft.font.width(text) / -2,
                20,
                0xFFFFFF,
                true
            )
        }

        guiGraphics.pose().popPose()
    }

    // Raise to the power of 64
    private fun fadeIn(t: Float): Float {
        val t4 = t * t * t * t
        val t16 = t4 * t4 * t4 * t4
        return t16 * t16 * t16 * t16
    }

    // Use the stroke list + current yaw and pitch different to construct a list of points to be used to create multiple curves
    private fun renderBranchLines(
        poseStack: PoseStack,
        vertexConsumer: VertexConsumer,
        yawDiff: Float,
        pitchDiff: Float,
        color: Int,
        spellPreparedTime: Float,
    ) {
        val yawDiff = yawDiff.coerceAtMost(STROKE_THRESHOLD)
        val pitchDiff = pitchDiff.coerceAtMost(STROKE_THRESHOLD)

        val grid = Array(SymbologyConfig.maxBranchStrokes * 2 + 1) {
            Array(SymbologyConfig.maxBranchStrokes * 2 + 1) {
                EnumSet.noneOf(BranchStroke::class.java)
            }
        }

        val offset = grid.size / 2

        run {
            var x = offset
            var y = offset

            for (stroke in currentStrokes) {
                x -= stroke.x
                y -= stroke.y

                grid[x][y].add(stroke)
            }
        }

        var x = offset
        var y = offset

        val scale = STROKE_LENGTH / STROKE_THRESHOLD
        val magnitude = max(abs(yawDiff), abs(pitchDiff)) * scale

        if (spellPreparedTime <= 0) {
            for (stroke in currentStrokes) {
                poseStack.translate(stroke.x * STROKE_LENGTH.toFloat(), stroke.y * STROKE_LENGTH.toFloat(), 0f)
            }

            run {
                val stroke = BranchStroke.byAngle(pitchDiff, yawDiff)

                if (stroke != pointedStroke) {
                    lastPointedStroke = pointedStroke
                    pointedStroke = stroke
                    strokeChangeTime = Util.getMillis()
                }

                if (lastPointedStroke != null) {
                    if (pointedStroke != null) {
                        val t = ((Util.getMillis() - strokeChangeTime) / 50f).coerceAtMost(5f) / 5f

                        val x = lerp(lastPointedStroke!!.x, pointedStroke!!.x, t)
                        val y = lerp(lastPointedStroke!!.y, pointedStroke!!.y, t)

                        poseStack.translate(x * magnitude, y * magnitude, 0f)
                    }
                } else if (stroke != null) {
                    poseStack.translate(stroke.x * magnitude, stroke.y * magnitude, 0f)
                }
            }
        }

        fun connectsTo(
            x: Int,
            y: Int,
            cellDirections: EnumSet<BranchStroke>,
            connection: BranchStroke,
            last: Boolean,
            spell: SpellSymbol? = currentEffect,
            finalX: Int = -1,
            finalY: Int = -1,
        ): Boolean {
            val otherCell = grid[x - connection.x][y - connection.y]

            if (otherCell.isEmpty()) {
                return false
            }

            val extraConnection = spell?.extraConnection?.getOrNull()

            if (extraConnection != null && ((last && extraConnection == connection) || (x - extraConnection.opposite.x == finalX && y - extraConnection.opposite.y == finalY))) {
                return true
            }

            val blockConnection = cellDirections.all { stroke ->
                otherCell.all { otherStroke ->
                    if (stroke.axis != otherStroke.axis) {
                        if (stroke == connection || otherStroke == connection.opposite) {
                            // Perpendicular going in same direction
                            return@all true
                        }
                    }

                    if (stroke.axis == otherStroke.axis) {
                        if (stroke.axis != connection.axis || otherStroke.axis != connection.axis) {
                            // Parallel going in same axis
                            return@all true
                        }
                    }

                    false
                }
            }

            return !blockConnection
        }

        var lastX = offset
        var lastY = offset

        if (currentEffect != null) {
            for (stroke in currentStrokes) {
                lastX -= stroke.x
                lastY -= stroke.y
            }
        }

        for ((index, stroke) in currentStrokes.withIndex()) {
            x -= stroke.x
            y -= stroke.y

            val directions = grid[x][y]

            val renderX = (x - offset) * STROKE_LENGTH.toFloat()
            val renderY = (y - offset) * STROKE_LENGTH.toFloat()

            val last = index == currentStrokes.lastIndex

            val lastX = if (currentEffect != null) lastX else -1
            val lastY = if (currentEffect != null) lastY else -1

            renderCell(
                poseStack,
                vertexConsumer,
                renderX,
                renderY,
                stroke.opposite,
                connectsTo(x, y, directions, BranchStroke.UP, last, currentEffect, lastX, lastY),
                connectsTo(x, y, directions, BranchStroke.DOWN, last, currentEffect, lastX, lastY),
                connectsTo(x, y, directions, BranchStroke.LEFT, last, currentEffect, lastX, lastY),
                connectsTo(x, y, directions, BranchStroke.RIGHT, last, currentEffect, lastX, lastY),
                color,
                directions,
            )
        }

        if (spellPreparedTime <= 0) {
            val stroke = BranchStroke.byAngle(pitchDiff, yawDiff)

            val renderX = (x - offset) * STROKE_LENGTH.toFloat()
            val renderY = (y - offset) * STROKE_LENGTH.toFloat()

            fun directionFullness(direction: BranchStroke): Float {
                return if (stroke == direction || stroke == null) {
                    1f
                } else {
                    1 - (magnitude / STROKE_LENGTH).coerceAtMost(1f)
                }
            }

            renderReference(
                poseStack,
                vertexConsumer,
                renderX,
                renderY,
                directionFullness(BranchStroke.UP),
                directionFullness(BranchStroke.DOWN),
                directionFullness(BranchStroke.LEFT),
                directionFullness(BranchStroke.RIGHT),
            )

            val end = if (stroke == null) {
                Vector2f(renderX - yawDiff * scale, renderY - pitchDiff * scale)
            } else {
                Vector2f(renderX - stroke.x * magnitude, renderY - stroke.y * magnitude)
            }

            val pose = poseStack.last()

            blit(
                vertexConsumer,
                renderX,
                renderY,
                end.x,
                end.y,
                pose.pose(),
                1f,
                STANDARD_GHOST_STROKE_COLOR,
                255,
                false,
            )

            if (stroke != null) {
                val strokes = StrokeArray(currentStrokes + stroke)
                val registry = Minecraft.getInstance().level!!.registryAccess().registryOrThrow(SpellSymbol.REGISTRY)
                val effect = SpellSymbol.getEffect(registry, strokes)

                val nextX = x - stroke.x
                val nextY = y - stroke.y
                val connectionDirections = EnumSet.copyOf(grid[nextX][nextY])

                connectionDirections.add(stroke)

                val last = effect != null

                fun ghostConnection(direction: BranchStroke) =
                    connectsTo(nextX, nextY, connectionDirections, direction, last, effect)

                renderCell(
                    poseStack,
                    vertexConsumer,
                    (nextX - offset) * STROKE_LENGTH.toFloat(),
                    (nextY - offset) * STROKE_LENGTH.toFloat(),
                    stroke.opposite,
                    ghostConnection(BranchStroke.UP),
                    ghostConnection(BranchStroke.DOWN),
                    ghostConnection(BranchStroke.LEFT),
                    ghostConnection(BranchStroke.RIGHT),
                    INTERSECTION_GHOST_STROKE_COLOR,
                    EnumSet.noneOf(BranchStroke::class.java),
                )
            }

            renderReference(
                poseStack,
                vertexConsumer,
                end.x,
                end.y,
                1 - directionFullness(BranchStroke.DOWN),
                1 - directionFullness(BranchStroke.UP),
                1 - directionFullness(BranchStroke.RIGHT),
                1 - directionFullness(BranchStroke.LEFT),
            )
        }
    }

    // Simulate quad strip with normal quads
    private fun quadStrip(
        pairIndex: Int,
        pairCount: Int,
        vertex1: (next: Boolean) -> Unit,
        vertex2: (next: Boolean) -> Unit,
    ) {
        if (pairIndex == 0) {
            vertex1(false)
            vertex2(false)
        } else {
            vertex2(false)
            vertex1(false)

            if (pairIndex != pairCount - 1) {
                vertex1(true)
                vertex2(true)
            }
        }
    }

    fun render(buffer: VertexConsumer, poseStack: PoseStack, point: Point) {
        render(buffer, point.x, point.y, poseStack, point)
    }

    fun render(buffer: VertexConsumer, x: Float, y: Float, poseStack: PoseStack, point: Point) {
        if (point.next.isEmpty()) {
            return
        }

        for (center in point.next) {
            if (center.next.isEmpty()) {
                render(buffer, x, y, poseStack, point, center)
            } else {
                for (end in center.next) {
                    render(buffer, x, y, poseStack, point, center, end)

                    render(
                        buffer,
                        point.currentX + center.currentX + end.currentX,
                        point.currentY + center.currentY + end.currentY,
                        poseStack,
                        end,
                    )
                }
            }
        }
    }

    fun render(buffer: VertexConsumer, x: Float, y: Float, poseStack: PoseStack, from: Point, to: Point) {
        val xOffset = x
        val yOffset = y
        val angle = atan2(to.currentY - from.currentY, from.currentX - to.currentX) + Mth.HALF_PI
        val xDir = Mth.cos(angle)
        val yDir = Mth.sin(angle)
        val pose = poseStack.last()

        repeat(HALF_VERTEX_COUNT * 2 - 1) {
            val t = it / (HALF_VERTEX_COUNT * 2f - 1f)
            val x = lerp(from.currentX, from.currentX + to.currentX, t)
            val y = lerp(from.currentY, from.currentY + to.currentY, t)

            val color = FastColor.ARGB32.color(255, FastColor.ARGB32.lerp(t, from.color, to.color))
            val distance = STROKE_RADIUS

            quadStrip(
                it,
                HALF_VERTEX_COUNT * 4,
                {
                    buffer.addVertex(
                        pose,
                        x - xDir * distance + xOffset,
                        y - yDir * distance + yOffset,
                        0f,
                    ).setColor(color)
                },
                {
                    buffer.addVertex(
                        pose,
                        x + xDir * distance + xOffset,
                        y + yDir * distance + yOffset,
                        0f,
                    ).setColor(color)
                },
            )
        }
    }

    fun render(buffer: VertexConsumer, x: Float, y: Float, poseStack: PoseStack, from: Point, center: Point, to: Point) {
        val pose = poseStack.last()

        val xOffset = x
        val yOffset = y

        val ax = from.currentX
        val ay = from.currentY
        val bx = ax + center.currentX
        val by = ay + center.currentY
        val cx = bx + to.currentX
        val cy = by + to.currentY

        repeat(HALF_VERTEX_COUNT * 4 - 1) {
            val t = it / (HALF_VERTEX_COUNT * 4f - 1f)
            val t1 = (it + 1) / (HALF_VERTEX_COUNT * 4f - 1f)

            val x = getPoint(ax, bx, cx, t)
            val y = getPoint(ay, by, cy, t)

            val x1 = getPoint(ax, bx, cx, t1)
            val y1 = getPoint(ay, by, cy, t1)

            val angle = atan2(y1 - y, x1 - x) + Mth.HALF_PI
            val xDir = Mth.cos(angle)
            val yDir = Mth.sin(angle)
            val distance = STROKE_RADIUS

            val baseColor = if (t < 0.5f) {
                FastColor.ARGB32.lerp(t * 2f, from.color, center.color)
            } else {
                FastColor.ARGB32.lerp(t * 2f - 1f, center.color, to.color)
            }

            val color = FastColor.ARGB32.color(255, baseColor)

            quadStrip(
                it,
                HALF_VERTEX_COUNT * 4,
                {
                    buffer.addVertex(
                        pose,
                        x - xDir * distance + xOffset,
                        y - yDir * distance + yOffset,
                        0f,
                    ).setColor(color)
                },
                {
                    buffer.addVertex(
                        pose,
                        x + xDir * distance + xOffset,
                        y + yDir * distance + yOffset,
                        0f,
                    ).setColor(color)
                },
            )
        }
    }

    private fun getPoint(from: Float, center: Float, to: Float, t: Float): Float {
        val controlA = lerp(from, center, 0.5f)
        val controlB = lerp(center, to, 0.5f)

        if (t < 0.25f) {
            return lerp(from, controlA, t * 4f)
        }

        if (t > 0.75f) {
            return lerp(controlB, to, (t - 0.75f) * 4f)
        }

        val t = t * 2f - 0.5f

        return lerp(
            lerp(controlA, center, t),
            lerp(center, controlB, t),
            t,
        )
    }

    private fun timeOffset(): Float {
        return Util.getMillis() / 2000f
    }

    class Point(
        val previous: Point?,
        val next: MutableList<Point>,
        var x: Float,
        var y: Float,
        val lastX: Float,
        val lastY: Float,
        val lastChange: Long,
        var type: Type,
    ) {
        val currentX
            get() = lerp(lastX, x, t) * STROKE_LENGTH

        val currentY
            get() = lerp(lastY, y, t) * STROKE_LENGTH

        private val t
            get() = ((Util.getMillis() - lastChange) / 50f).coerceAtMost(5f) / 5f

        val color: Int
            get() = when (type) {
                Type.Drawn -> FINALIZED_STROKE_COLOR
                Type.Drawing -> STANDARD_GHOST_STROKE_COLOR
                Type.Ghost -> INTERSECTION_GHOST_STROKE_COLOR
                Type.Reference -> REFERENCE_COLOR
            }

        enum class Type {
            Drawn,
            Drawing,
            Ghost,
            Reference,
        }
    }
}
