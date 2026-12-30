package net.msrandom.witchery.dreams.client

import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import org.joml.Intersectiond
import org.tinspin.index.BoxMultimap
import org.tinspin.index.Index.BoxIterator
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.nextDown
import kotlin.math.nextUp

data class DisturbanceField(val x: Int, val y: Int, val z: Int, val radius: Float)

data class FieldChange(val before: DisturbanceField?, val after: DisturbanceField?)

object DisturbanceTracker {
    private val fields = BoxMultimap.Factory.createRStarTree<DisturbanceField>(3)
    private val queryMin = DoubleArray(3)
    private val queryMax = DoubleArray(3)

    private fun insert(field: DisturbanceField) {
        fields.insert(fieldMin(field), fieldMax(field), field)
    }

    private fun fieldMin(field: DisturbanceField) = doubleArrayOf(
        field.x.toDouble() - field.radius,
        field.y.toDouble() - field.radius,
        field.z.toDouble() - field.radius
    )

    private fun fieldMax(field: DisturbanceField) = doubleArrayOf(
        field.x.toDouble() + field.radius,
        field.y.toDouble() + field.radius,
        field.z.toDouble() + field.radius
    )

    fun refreshSections(
        changes: Iterable<FieldChange>,
        refreshSection: (SectionPos) -> Unit,
    ) {
        for ((before, after) in changes) {
            if (before != after && before != null) {
                check(fields.remove(fieldMin(before), fieldMax(before), before))
            }
        }

        val query = fields.queryIntersect(queryMin, queryMax)

        for ((before, after) in changes) {
            if (before == after) {
                continue
            }

            fun visit(section: SectionPos, size: Int) {
                val maxSection = section.offset(size, size, size)

                val min = BlockPos(
                    section.minBlockX(),
                    section.minBlockY(),
                    section.minBlockZ(),
                )

                val max = BlockPos(
                    maxSection.minBlockX(),
                    maxSection.minBlockY(),
                    maxSection.minBlockZ(),
                )

                val oldState = relation(before, min, max)
                val newState = relation(after, min, max)

                if (oldState == newState && oldState != Relation.Partial) {
                    return
                }

                if (masked(min, max, query)) {
                    return
                }

                if (size == 1) {
                    refreshSection(section)
                    return
                }

                val half = size / 2
                for (dx in 0..1) {
                    for (dy in 0..1) {
                        for (dz in 0..1) {
                            visit(section.offset(dx * half, dy * half, dz * half), half)
                        }
                    }
                }
            }

            visitRoot(bounds(before, after), ::visit)
        }

        for ((before, after) in changes) {
            if (before != after && after != null) {
                insert(after)
            }
        }
    }

    private fun visitRoot(
        bounds: Pair<SectionPos, SectionPos>,
        visit: (SectionPos, Int) -> Unit,
    ) {
        val (min, max) = bounds
        val width = maxOf(
            max.x - min.x + 1,
            max.y - min.y + 1,
            max.z - min.z + 1,
        )

        var size = 1

        while (size < width) {
            size = size shl 1
        }

        visit(min, size)
    }

    private fun masked(
        min: BlockPos,
        max: BlockPos,
        query: BoxIterator<DisturbanceField>,
    ): Boolean {
        queryMin[0] = min.x.toDouble()
        queryMin[1] = min.y.toDouble()
        queryMin[2] = min.z.toDouble()

        queryMax[0] = max.x.toDouble()
        queryMax[1] = max.y.toDouble()
        queryMax[2] = max.z.toDouble()

        query.reset(queryMin, queryMax)

        while (query.hasNext()) {
            val candidate = query.next().value()
            if (relation(candidate, min, max) == Relation.Inside) {
                return true
            }
        }

        return false
    }

    private fun relation(field: DisturbanceField?, min: BlockPos, max: BlockPos): Relation {
        if (field == null) {
            return Relation.Outside
        }

        val outer = ceil(field.radius)
        if (
            !Intersectiond.testAabSphere(
                min.x.toDouble(),
                min.y.toDouble(),
                min.z.toDouble(),
                max.x.toDouble(),
                max.y.toDouble(),
                max.z.toDouble(),
                field.x.toDouble(),
                field.y.toDouble(),
                field.z.toDouble(),
                (outer * outer).toDouble(),
            )
        ) {
            return Relation.Outside
        }

        val inner = floor(field.radius)
        if (field.radius < 0.0) {
            return Relation.Partial
        }

        val dx = max(abs(field.x.toDouble() - min.x), abs(field.x.toDouble() - max.x))
        val dy = max(abs(field.y.toDouble() - min.y), abs(field.y.toDouble() - max.y))
        val dz = max(abs(field.z.toDouble() - min.z), abs(field.z.toDouble() - max.z))

        if (dx * dx + dy * dy + dz * dz <= inner * inner) {
            return Relation.Inside
        }

        return Relation.Partial
    }

    private fun bounds(before: DisturbanceField?, after: DisturbanceField?): Pair<SectionPos, SectionPos> {
        fun lower(value: Int, field: DisturbanceField) =
            SectionPos.blockToSectionCoord(floor(value.toDouble() - field.radius)) - 1

        fun upper(value: Int, field: DisturbanceField) =
            SectionPos.blockToSectionCoord(ceil(value.toDouble() + field.radius))

        val minX = min(
            before?.let { lower(it.x, it) } ?: Int.MAX_VALUE,
            after?.let { lower(it.x, it) } ?: Int.MAX_VALUE,
        )

        val minY = min(
            before?.let { lower(it.y, it) } ?: Int.MAX_VALUE,
            after?.let { lower(it.y, it) } ?: Int.MAX_VALUE,
        )

        val minZ = min(
            before?.let { lower(it.z, it) } ?: Int.MAX_VALUE,
            after?.let { lower(it.z, it) } ?: Int.MAX_VALUE,
        )

        val maxX = max(
            before?.let { upper(it.x, it) } ?: Int.MIN_VALUE,
            after?.let { upper(it.x, it) } ?: Int.MIN_VALUE,
        )

        val maxY = max(
            before?.let { upper(it.y, it) } ?: Int.MIN_VALUE,
            after?.let { upper(it.y, it) } ?: Int.MIN_VALUE,
        )

        val maxZ = max(
            before?.let { upper(it.z, it) } ?: Int.MIN_VALUE,
            after?.let { upper(it.z, it) } ?: Int.MIN_VALUE,
        )

        return SectionPos.of(minX, minY, minZ) to SectionPos.of(maxX, maxY, maxZ)
    }

    enum class Relation {
        Outside,
        Inside,
        Partial,
    }
}
