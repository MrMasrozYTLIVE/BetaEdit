package dev.mitask.betaedit.mixin

import dev.mitask.betaedit.BetaEdit
import dev.mitask.betaedit.util.RenderUtil
import org.lwjgl.opengl.GL11
import net.minecraft.client.render.Tessellator
import net.minecraft.client.render.WorldRenderer
import net.minecraft.client.render.platform.Lighting
import net.minecraft.entity.LivingEntity
import net.minecraft.entity.player.ClientPlayerEntity
import net.modificationstation.stationapi.api.util.math.Vec3d
import net.modificationstation.stationapi.api.util.math.Vec4f
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.Unique
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
import kotlin.math.abs

@Mixin(WorldRenderer::class)
@Suppress("NonJavaMixin")
class WorldRendererMixin {
    private companion object {
        @Unique
        private val renderDistance = 128
        // Due to the new method I can calculate squared distance with ~3% error on average
    }

    @Inject(method = ["Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/entity/LivingEntity;ID)I"], at = [At("TAIL")])
    fun render(camera: LivingEntity, layer: Int, tickDelta: Double, cir: CallbackInfoReturnable<Int>) {
        if(layer != 0) return
        if(camera !is ClientPlayerEntity) return

        val user = BetaEdit.getUser(camera.name)
        val cuboid = user.getCuboid() ?: return

        if(cuboid.volume == 0L) return

        val cameraPos = camera.getPosition(tickDelta.toFloat())
        val dx = abs(cameraPos.x - cuboid.center.x)
        val dy = abs(cameraPos.z - cuboid.center.y)
        val distance = if(dy > dx) (0.41 * dx + 0.942246 * dy) else (0.942246 * dx + 0.41 * dy)
        if(distance > renderDistance) return

        val tessellator = Tessellator.INSTANCE

        Lighting.turnOff()

        val camX = camera.prevX + (camera.x - camera.prevX) * tickDelta
        val camY = camera.prevY + (camera.y - camera.prevY) * tickDelta
        val camZ = camera.prevZ + (camera.z - camera.prevZ) * tickDelta

        GL11.glDisable(GL11.GL_TEXTURE_2D)
//        GL11.glEnable(GL11.GL_BLEND)
//        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
//        GL11.glDepthMask(false)
//        GL11.glDisable(GL11.GL_CULL_FACE)

        val faceColor = Vec4f(1.0f, 0.0f, 0.0f, 0.6f)

        val size = 0.025

        val minX = cuboid.minX.toDouble()
        val minY = cuboid.minY.toDouble()
        val minZ = cuboid.minZ.toDouble()
        val maxX = (cuboid.maxX + 1).toDouble()
        val maxY = (cuboid.maxY + 1).toDouble()
        val maxZ = (cuboid.maxZ + 1).toDouble()

        // See RenderUtil.kt for coords explanation
        val bottomNorthWest = Vec3d(minX, minY, minZ)
        val bottomNorthEast = Vec3d(maxX, minY, minZ)
        val bottomSouthWest = Vec3d(minX, minY, maxZ)
        val bottomSouthEast = Vec3d(maxX, minY, maxZ)
        val topNorthWest = Vec3d(minX, maxY, minZ)
        val topNorthEast = Vec3d(maxX, maxY, minZ)
        val topSouthWest = Vec3d(minX, maxY, maxZ)
        val topSouthEast = Vec3d(maxX, maxY, maxZ)

        // Top
        RenderUtil.drawCube(
            topNorthWest,
            topSouthWest,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            topSouthWest,
            topSouthEast,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            topNorthEast,
            topSouthEast,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            topNorthWest,
            topNorthEast,
            tessellator, camX, camY, camZ, faceColor, size
        )

        // Bottom
        RenderUtil.drawCube(
            bottomNorthWest,
            bottomSouthWest,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            bottomSouthWest,
            bottomSouthEast,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            bottomNorthEast,
            bottomSouthEast,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            bottomNorthWest,
            bottomNorthEast,
            tessellator, camX, camY, camZ, faceColor, size
        )

        // Sides
        RenderUtil.drawCube(
            bottomNorthWest,
            topNorthWest,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            bottomNorthEast,
            topNorthEast,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            bottomSouthWest,
            topSouthWest,
            tessellator, camX, camY, camZ, faceColor, size
        )
        RenderUtil.drawCube(
            bottomSouthEast,
            topSouthEast,
            tessellator, camX, camY, camZ, faceColor, size
        )

//        GL11.glEnable(GL11.GL_CULL_FACE)
//        GL11.glDepthMask(true)
//        GL11.glDisable(GL11.GL_BLEND)
        GL11.glEnable(GL11.GL_TEXTURE_2D)

        Lighting.turnOn()
    }
}