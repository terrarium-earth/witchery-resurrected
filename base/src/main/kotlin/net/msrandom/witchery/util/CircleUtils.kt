package net.msrandom.witchery.util

object CircleUtils {
    private const val HOLLOW_CIRCLE_BORDER_RADIUS = 2

    /**
     * Simple function that uses the midpoint circle algorithm to iterate over filled circle points.
     * @param radius The radius of the circle to be drawn
     * @param action The callback to be called for each point. This may be called more than once for the same point.
     */
    @JvmStatic
    fun filled(radius: Int, action: PointCallback2D) {
        filled(radius, action, action)
    }

    @JvmStatic
    fun filled(radius: Int, action: PointCallback2D, edge: PointCallback2D = action) {
        if (radius <= 0) {
            return
        }

        if (radius == 1) {
            action(0, 0)
            return
        }

        var x = radius
        var y = 0
        var p = 1 - x

        while (x >= y) {
            for (i in -x..x) {
                if (i == -x || i == x) {
                    edge(i, y)
                } else {
                    action(i, y)
                }
            }

            for (i in -y..y) {
                if (i == -y || i == y) {
                    edge(i, x)
                } else {
                    action(i, x)
                }
            }

            for (i in -x..x) {
                if (i == -x || i == x) {
                    edge(i, -y)
                } else {
                    action(i, -y)
                }
            }

            for (i in -y..y) {
                if (i == -y || i == y) {
                    edge(i, -x)
                } else {
                    action(i, -x)
                }
            }

            ++y
            p += if (p < 0) {
                2 * y + 1
            } else {
                --x
                2 * (y - x + 1)
            }
        }
    }

    /**
     * Simple function that uses the midpoint circle algorithm to iterate over circle circumference points.
     * @param radius The radius of the circle to be drawn
     * @param action The callback to be called for each point. This may be called more than once for the same point.
     */
    @JvmStatic
    fun hollow(radius: Int, action: PointCallback2D) {
        if (radius <= 0) {
            return
        } else if (radius == 1) {
            action(0, 0)
        } else {
            var x = radius
            var y = 0
            var p = 1 - x

            while (x >= y) {
                action(-x, y)
                action(x, y)
                action(-y, x)
                action(y, x)
                action(-x, -y)
                action(x, -y)
                action(-y, -x)
                action(y, -x)

                ++y
                p += if (p < 0) {
                    HOLLOW_CIRCLE_BORDER_RADIUS * y + 1
                } else {
                    --x
                    HOLLOW_CIRCLE_BORDER_RADIUS * (y - x + 1)
                }
            }
        }
    }

    @JvmStatic
    fun filledSphere(radius: Int, trim: Int = 1, action: PointCallback3D) {
        if (radius <= 0) {
            return
        }

        val radiusSq = radius * radius - trim

        for (r in 1..radius) {
            for (x in -r..r) {
                for (y in -r..r) {
                    if (x * x + y * y + r * r >= radiusSq) {
                        continue
                    }

                    action(x, y, -r)
                    action(x, y, r)
                    action(x, r, y)
                    action(x, -r, y)
                    action(r, x, y)
                    action(-r, x, y)
                }
            }
        }
    }

    fun hollowSphere(radius: Int, action: PointCallback3D) {
        if (radius == 1) {
            action(0, 0, 0)
            return
        }

        var x = radius - 1
        var y = 0
        var p = 1 - x

        while (x >= y) {
            sphereCircle(y, x, p, action)
            ++y
            if (p < 0) {
                p += 2 * y + 1
            } else {
                --x
                p += 2 * (y - x + 1)
            }
        }
    }

    private fun sphereCircle(y: Int, radius: Int, p: Int, action: PointCallback3D) {
        var x = radius
        var z = 0
        var p = p

        while (x >= z) {
            action(x, y, z)
            action(-x, y, z)
            action(x, -y, z)
            action(-x, -y, z)
            action(x, y, -z)
            action(-x, y, -z)
            action(x, -y, -z)
            action(-x, -y, -z)
            action(z, y, x)
            action(-z, y, x)
            action(z, -y, x)
            action(-z, -y, x)
            action(z, y, -x)
            action(-z, y, -x)
            action(z, -y, -x)
            action(-z, -y, -x)
            action(+y, +x, z)
            action(-y, +x, z)
            action(+y, -x, z)
            action(-y, -x, z)
            action(+y, +x, -z)
            action(-y, +x, -z)
            action(+y, -x, -z)
            action(-y, -x, -z)
            action(z, +x, y)
            action(-z, +x, y)
            action(z, -x, y)
            action(-z, -x, y)
            action(z, +x, -y)
            action(-z, +x, -y)
            action(z, -x, -y)
            action(-z, -x, -y)
            ++z

            if (p < 0) {
                p += 2 * z + 1
            } else {
                --x
                p += 2 * (z - x + 1)
            }
        }
    }
}
