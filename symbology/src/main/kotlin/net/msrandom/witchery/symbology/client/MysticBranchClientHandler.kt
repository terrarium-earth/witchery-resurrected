package net.msrandom.witchery.symbology.client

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
import net.msrandom.witchery.symbology.WitcherySymbology
import net.msrandom.witchery.symbology.item.MysticBranchHandler
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.msrandom.witchery.symbology.network.PacketSpellPrepared
import net.msrandom.witchery.symbology.spell.MysticBranchDirection
import net.msrandom.witchery.symbology.spell.SpellSymbol
import net.msrandom.witchery.symbology.spell.StrokeArray
import net.msrandom.witchery.util.lerp
import java.util.*
import kotlin.math.abs
import kotlin.math.atan2

// Reference: around crosshair, all directions besides the one being drawn get shrunk as its drawn
// Cells: points with 4 possible directions flagged on them, a line is drawn from the edge of the cell in each direction to the center
// Ghost: a special cell that predicts the "inferred" directions that will be created after a cell is added
// For lerping:
//   The line currently being drawn should simply be lerped across its points
//   The ghost should be rotated to match the direction of its new for, and the directions that don't match should shrink
object MysticBranchClientHandler : MysticBranchHandler {
    val LAYER_ID = WitcherySymbology.identifier("mystic_branch")

    private const val HALF_VERTEX_COUNT = 16

    private const val INITIAL_COLOR = 0x005400ffu
    private const val REFERENCE_COLOR = 0x205400ffu
    private const val STANDARD_GHOST_STROKE_COLOR = 0xff5400ffu
    private const val INTERSECTION_GHOST_STROKE_COLOR = 0xffff7554u
    private const val FINALIZED_STROKE_COLOR = 0xff540075u
    private const val DIRECTIONAL_ARROW_COLOR = 0x540075

    private const val STROKE_THRESHOLD = 7f
    private const val STROKE_LENGTH = 32
    private const val STROKE_RADIUS = 3f
    private const val DIRECTION_ARROW_LENGTH = 12

    private var currentEffect: SpellSymbol? = null
    private var spellPreparedTime = 0L
    private var pitch = 0f
    private var yaw = 0f
    private val currentStrokes = mutableListOf<MysticBranchDirection>()
    private var pointedStroke: MysticBranchDirection? = null
    private var lastPointedStroke: MysticBranchDirection? = null
    private var strokeChangeTime = 0L

    private var start: Point? = null
    private var last: Point? = null

    private lateinit var grid: Array<Array<EnumSet<MysticBranchDirection>>>

    private var gridPosX = -1
    private var gridPosY = -1

    private fun makeGrid() = Array(SymbologyConfig.maxBranchStrokes * 2 + 2) {
        Array(SymbologyConfig.maxBranchStrokes * 2 + 2) {
            EnumSet.noneOf(MysticBranchDirection::class.java)
        }
    }

    fun distanceFromCenter(t: Float): Float {
        val preparationT = preparationT()
        val extent = lerp(1f, 0.5f, preparationT)
        val offset = lerp(0f, 0.25f, preparationT)

        return Mth.sin((2 * Mth.PI * t + (Mth.sin(2 * Mth.PI * t - 1.0284293f) * 0.75f + 0.5f) + 0.6f) - 2.0284293f) * extent * 0.5f + 0.75f + offset
    }

    private fun setup() {
        start = Point(
            null,
            mutableListOf(),
            0f,
            0f,
            0f,
            0f,
            0,
            Point.Type.Initial,
        )
    }

    private fun updateGrid(stroke: MysticBranchDirection, previous: Point) {
        if (!::grid.isInitialized || grid.size < SymbologyConfig.maxBranchStrokes * 2 + 2) {
            grid = makeGrid()
        }

        if (gridPosX == -1 || gridPosY == -1) {
            val offset = grid.size / 2

            gridPosX = offset
            gridPosY = offset
        }

        gridPosX -= stroke.x
        gridPosY -= stroke.y

        val connections = grid[gridPosX][gridPosY]
        connections.add(stroke)

        previous.type = Point.Type.Drawn
        previous.lastX = previous.x * 0.5f
        previous.lastY = previous.y * 0.5f
        previous.x = stroke.x.toFloat()
        previous.y = stroke.y.toFloat()
        previous.lastChange = Util.getMillis()

        fun addConnection(direction: MysticBranchDirection) {
            if (connectsTo(gridPosX, gridPosY, connections, direction)) {
                val next = Point(
                    previous,
                    mutableListOf(),
                    direction.x.toFloat(),
                    direction.y.toFloat(),
                    0f,
                    0f,
                    Util.getMillis(),
                    Point.Type.Automatic,
                )

                previous.next.add(next)

                next.next.add(
                    Point(
                        previous,
                        mutableListOf(),
                        direction.x.toFloat(),
                        direction.y.toFloat(),
                        0f,
                        0f,
                        Util.getMillis(),
                        Point.Type.Automatic,
                    )
                )
            }
        }

        addConnection(MysticBranchDirection.UP)
        addConnection(MysticBranchDirection.DOWN)
        addConnection(MysticBranchDirection.LEFT)
        addConnection(MysticBranchDirection.RIGHT)
    }

    fun prepareStatic(symbol: SpellSymbol) {
        reset()
        setup()

        var last = start!!
        for (direction in symbol.strokes) {
            val next = Point(
                last,
                mutableListOf(),
                direction.x.toFloat(),
                direction.y.toFloat(),
                0f,
                0f,
                0,
                Point.Type.Drawn,
            )

            last.next.add(next)
            last = next

            updateGrid(direction, last)
        }

        finalizePoints(symbol, last)
    }

    private fun finalizePoints(effect: SpellSymbol, previous: Point) {
        if (effect.extraConnection.isPresent) {
            val direction = effect.extraConnection.get()

            val next = Point(
                previous,
                mutableListOf(),
                direction.x.toFloat(),
                direction.y.toFloat(),
                0f,
                0f,
                Util.getMillis(),
                Point.Type.Automatic,
            )

            previous.next.add(next)

            next.next.add(
                Point(
                    previous,
                    mutableListOf(),
                    direction.x.toFloat(),
                    direction.y.toFloat(),
                    0f,
                    0f,
                    Util.getMillis(),
                    Point.Type.Automatic,
                )
            )
        }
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

        setup()

        if (last == null) {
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

        val stroke = MysticBranchDirection.byAngle(pitchDiff, yawDiff) ?: return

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

        updateGrid(stroke, previous)

        pitch = entity.xRot
        yaw = entity.yHeadRot

        val strokes = StrokeArray(currentStrokes)

        val registry = level.registryAccess().registryOrThrow(SpellSymbol.REGISTRY)
        val effect = SpellSymbol.getEffect(registry, strokes)

        if (effect == null) {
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

            return
        }

        last = null

        finalizePoints(effect, previous)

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

        if (::grid.isInitialized) {
            for (sets in grid) {
                for (strokes in sets) {
                    strokes.clear()
                }
            }
        }

        gridPosX = -1
        gridPosY = -1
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

        val x = yawDiff.coerceAtMost(STROKE_THRESHOLD) / STROKE_THRESHOLD
        val y = pitchDiff.coerceAtMost(STROKE_THRESHOLD) / STROKE_THRESHOLD

        if (last != null) {
            last!!.x = x * 2
            last!!.y = y * 2
        }

        var totalMovementX = 0f
        var totalMovementY = 0f
        for (stroke in currentStrokes) {
            val strokeX = stroke.x * STROKE_LENGTH.toFloat()
            val strokeY = stroke.y * STROKE_LENGTH.toFloat()

            guiGraphics.pose().translate(strokeX, strokeY, 0f)

            totalMovementX += strokeX
            totalMovementY += strokeY
        }

        if (currentEffect == null) {
            guiGraphics.pose().translate(x * STROKE_LENGTH, y * STROKE_LENGTH, 0f)
        } else {
            val preparationT = preparationT()
            guiGraphics.pose().translate((totalMovementX * -0.5f) * preparationT, (totalMovementY * -0.5f) * preparationT, 0f)
            guiGraphics.pose().translate(STROKE_LENGTH * -0.5f, 0f, 0f)
        }

        render(buffer, guiGraphics.pose())
        guiGraphics.pose().popPose()
        buffer.build()?.let(BufferUploader::drawWithShader)

        if (effect != null) {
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

        revertGlState()
        guiGraphics.pose().popPose()
        return
    }

    private fun preparationT(): Float {
        return if (currentEffect != null) {
            ((Util.getMillis() - spellPreparedTime) * 0.02f).coerceAtMost(1f)
        } else {
            0f
        }
    }

    fun render(buffer: VertexConsumer, poseStack: PoseStack) {
        val point = start!!

        if (point.next.isEmpty()) {
            return
        }

        fun spline(previousColor: UInt, center: Point, x: Float, y: Float, d: Float) {
            val midX = x + center.currentX * 0.5f
            val midY = y + center.currentY * 0.5f

            if (center.next.isEmpty()) {
                render(buffer, x, y, midX, midY, previousColor, center.color, d, d + center.drawnEndDistance(), poseStack)
                return
            }

            for (end in center.next) {
                val nextColor = FastColor.ARGB32.lerp(0.5f, center.color.toInt(), end.color.toInt()).toUInt()

                val localEndX = midX + end.currentX * 0.5f
                val localEndY = midY + end.currentY * 0.5f

                val d2 = d + end.drawnEndDistance()

                render(
                    buffer,
                    x,
                    y,
                    midX,
                    midY,
                    localEndX,
                    localEndY,
                    previousColor,
                    center.color,
                    nextColor,
                    d,
                    d2,
                    poseStack,
                )

                spline(
                    nextColor,
                    end,
                    localEndX,
                    localEndY,
                    d2,
                )
            }
        }

        val timeOffset = -timeOffset()
        val preparationT = preparationT()
        val baseDt = lerp(timeOffset * 0.25f, timeOffset, preparationT)

        for (center in point.next) {
            val midX = point.currentX + center.currentX * 0.5f
            val midY = point.currentY + center.currentY * 0.5f

            val midColor = FastColor.ARGB32.lerp(0.5f, point.color.toInt(), center.color.toInt()).toUInt()

            val d2 = baseDt + center.drawnEndDistance()

            render(
                buffer,
                0f,
                0f,
                midX,
                midY,
                FastColor.ARGB32.lerp(preparationT, point.color.toInt(), 0).toUInt(),
                FastColor.ARGB32.lerp(preparationT, midColor.toInt(), 0).toUInt(),
                baseDt,
                d2,
                poseStack,
            )

            spline(FastColor.ARGB32.lerp(preparationT, midColor.toInt(), 0).toUInt(), center, midX, midY, d2)
        }
    }

    private fun connectsTo(
        x: Int,
        y: Int,
        cellDirections: EnumSet<MysticBranchDirection>,
        connection: MysticBranchDirection,
    ): Boolean {
        val otherCell = grid
            .getOrNull(x - connection.x)
            ?.getOrNull(y - connection.y)
            ?: return false

        if (otherCell.isEmpty()) {
            return false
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

                if (stroke == otherStroke) {
                    return@all true
                }

                false
            }
        }

        if (blockConnection) {
            return false
        }

        if (cellDirections.all { it.opposite == connection }) {
            return false
        }

        return true
    }

    private fun render(
        buffer: VertexConsumer,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        color1: UInt,
        color2: UInt,
        d1: Float,
        d2: Float,
        poseStack: PoseStack,
    ) {
        val angle = atan2(y2 - y1, x2 - x1) + Mth.HALF_PI
        val xDir = Mth.cos(angle)
        val yDir = Mth.sin(angle)
        val pose = poseStack.last()

        val vertexCount = HALF_VERTEX_COUNT * 2 - 1

        repeat(vertexCount) {
            val t = (it + 1) / vertexCount.toFloat()
            val t1 = (it + 1) / vertexCount.toFloat()
            val x = lerp(x1, x2, t)
            val y = lerp(y1, y2, t)
            val x1 = lerp(x1, x2, t1)
            val y1 = lerp(y1, y2, t1)

            val baseColor = FastColor.ARGB32.lerp(t, color1.toInt(), color2.toInt())
            val preparedColor = preparationColor(baseColor)
            val distance = distanceFromCenter(lerp(d1, d2, t)) * STROKE_RADIUS
            val distance1 = distanceFromCenter(lerp(d1, d2, t1)) * STROKE_RADIUS

            buffer.addVertex(
                pose,
                x - xDir * distance,
                y - yDir * distance,
                0f,
            ).setColor(preparedColor)

            buffer.addVertex(
                pose,
                x1 - xDir * distance1,
                y1 - yDir * distance1,
                0f,
            ).setColor(preparedColor)

            buffer.addVertex(
                pose,
                x1 + xDir * distance1,
                y1 + yDir * distance1,
                0f,
            ).setColor(preparedColor)

            buffer.addVertex(
                pose,
                x + xDir * distance,
                y + yDir * distance,
                0f,
            ).setColor(preparedColor)
        }
    }

    private fun preparationColor(base: Int): Int {
        val effect = currentEffect ?: return base

        val color = if (effect.result is ProjectileSpellEffect) {
            FastColor.ARGB32.color(255, effect.result.color).toUInt()
        } else if (effect.result.isCurse) {
            0xffFF0000u
        } else {
            0xff00FF00u
        }

        return FastColor.ARGB32.lerp(preparationT(), base, color.toInt())
    }

    private fun render(
        buffer: VertexConsumer,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        x3: Float,
        y3: Float,
        color1: UInt,
        color2: UInt,
        color3: UInt,
        d1: Float,
        d2: Float,
        poseStack: PoseStack,
    ) {
        val pose = poseStack.last()
        val midD = lerp(d1, d2, 0.5f)

        val vertexCount = HALF_VERTEX_COUNT * 4 - 1
        repeat(vertexCount) {
            val t = it / vertexCount.toFloat()
            val t1 = (it + 1) / vertexCount.toFloat()

            val x = smoothCurve(x1, x2, x3, t)
            val y = smoothCurve(y1, y2, y3, t)

            val x1 = smoothCurve(x1, x2, x3, t1)
            val y1 = smoothCurve(y1, y2, y3, t1)

            val angle = atan2(y1 - y, x1 - x) + Mth.HALF_PI
            val xDir = Mth.cos(angle)
            val yDir = Mth.sin(angle)
            val distanceT = smoothCurve(d1, midD, d2, t)
            val distanceT1 = smoothCurve(d1, midD, d2, t1)
            val distance = distanceFromCenter(distanceT) * STROKE_RADIUS
            val distance1 = distanceFromCenter(distanceT1) * STROKE_RADIUS

            val baseColor = FastColor.ARGB32.lerp(
                t,
                FastColor.ARGB32.lerp(t, color1.toInt(), color2.toInt()),
                FastColor.ARGB32.lerp(t, color2.toInt(), color3.toInt()),
            )

            val preparedColor = preparationColor(baseColor)

            buffer.addVertex(
                pose,
                x - xDir * distance,
                y - yDir * distance,
                0f,
            ).setColor(preparedColor)

            buffer.addVertex(
                pose,
                x1 - xDir * distance1,
                y1 - yDir * distance1,
                0f,
            ).setColor(preparedColor)

            buffer.addVertex(
                pose,
                x1 + xDir * distance1,
                y1 + yDir * distance1,
                0f,
            ).setColor(preparedColor)

            buffer.addVertex(
                pose,
                x + xDir * distance,
                y + yDir * distance,
                0f,
            ).setColor(preparedColor)
        }
    }

    private fun smoothCurve(from: Float, center: Float, to: Float, t: Float): Float {
        return lerp(
            lerp(from, center, t),
            lerp(center, to, t),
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
        var lastX: Float,
        var lastY: Float,
        var lastChange: Long,
        var type: Type,
    ) {
        val currentX
            get() = lerp(lastX, x, t) * -STROKE_LENGTH

        val currentY
            get() = lerp(lastY, y, t) * -STROKE_LENGTH

        private val t
            get() = ((Util.getMillis() - lastChange) / 50f).coerceAtMost(5f) / 5f

        val color: UInt
            get() = when (type) {
                Type.Initial -> INITIAL_COLOR
                Type.Automatic -> FINALIZED_STROKE_COLOR
                Type.Drawn -> FINALIZED_STROKE_COLOR
                Type.Drawing -> STANDARD_GHOST_STROKE_COLOR
                Type.Ghost -> INTERSECTION_GHOST_STROKE_COLOR
                Type.Reference -> REFERENCE_COLOR
            }

        fun drawnEndDistance() = if (type == Type.Drawn) {
            t
        } else {
            1f
        }

        enum class Type {
            Initial,
            Automatic,
            Drawn,
            Drawing,
            Ghost,
            Reference,
        }
    }
}
