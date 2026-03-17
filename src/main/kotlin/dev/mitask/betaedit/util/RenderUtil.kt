package dev.mitask.betaedit.util

import net.minecraft.client.render.Tessellator
import net.modificationstation.stationapi.api.util.math.Vec3d
import net.modificationstation.stationapi.api.util.math.Vec4f

object RenderUtil {
    fun drawCube(pos1: Vec3d, pos2: Vec3d, tess: Tessellator, camX: Double, camY: Double, camZ: Double, color: Vec4f, size: Double = 0.0) {
        val minX = pos1.x - camX - size
        val minY = pos1.y - camY - size
        val minZ = pos1.z - camZ - size

        val maxX = pos2.x - camX + size
        val maxY = pos2.y - camY + size
        val maxZ = pos2.z - camZ + size

        tess.startQuads()
        tess.color(color.x, color.y, color.z, color.w)

        // https://upload.wikimedia.org/wikipedia/commons/e/ec/Cube_coords.png
        // Or Cube_coords.png
        // ---------------------
        // Positive X -> East
        // Negative X -> West
        // ---------------------
        // Positive Y -> Top
        // Negative Y -> Bottom
        // ---------------------
        // Positive Z -> South
        // Negative Z -> North

        // Top
        tess.vertex(minX, maxY, minZ)
        tess.vertex(minX, maxY, maxZ)
        tess.vertex(maxX, maxY, maxZ)
        tess.vertex(maxX, maxY, minZ)

        // Bottom
        tess.vertex(minX, minY, minZ)
        tess.vertex(maxX, minY, minZ)
        tess.vertex(maxX, minY, maxZ)
        tess.vertex(minX, minY, maxZ)

        // South
        tess.vertex(minX, minY, maxZ)
        tess.vertex(maxX, minY, maxZ)
        tess.vertex(maxX, maxY, maxZ)
        tess.vertex(minX, maxY, maxZ)

        // North
        tess.vertex(minX, minY, minZ)
        tess.vertex(minX, maxY, minZ)
        tess.vertex(maxX, maxY, minZ)
        tess.vertex(maxX, minY, minZ)

        // East
        tess.vertex(maxX, minY, minZ)
        tess.vertex(maxX, maxY, minZ)
        tess.vertex(maxX, maxY, maxZ)
        tess.vertex(maxX, minY, maxZ)

        // West
        tess.vertex(minX, maxY, minZ)
        tess.vertex(minX, minY, minZ)
        tess.vertex(minX, minY, maxZ)
        tess.vertex(minX, maxY, maxZ)

        tess.draw()
    }

    fun drawCuboid(cuboid: Cuboid, tess: Tessellator, camX: Double, camY: Double, camZ: Double, eps: Double, color: Vec4f) {
        val minX = cuboid.minX.toDouble() - eps
        val minY = cuboid.minY.toDouble() - eps
        val minZ = cuboid.minZ.toDouble() - eps
        val maxX = (cuboid.maxX + 1).toDouble() + eps
        val maxY = (cuboid.maxY + 1).toDouble() + eps
        val maxZ = (cuboid.maxZ + 1).toDouble() + eps

        drawCube(Vec3d(minX, minY, minZ), Vec3d(maxX, maxY, maxZ), tess, camX, camY, camZ, color)
    }
}