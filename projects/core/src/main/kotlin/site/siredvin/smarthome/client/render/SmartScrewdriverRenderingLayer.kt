package site.siredvin.smarthome.client.render

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import site.siredvin.broccolium.modules.base.ext.toVec3
import site.siredvin.smarthome.common.blockentity.SwitchBlockEntity
import site.siredvin.smarthome.common.item.target
import site.siredvin.smarthome.common.setup.ModItems
import kotlin.math.min

object SmartScrewdriverRenderingLayer {

    private val RED_COLOR = floatArrayOf(1.0F, 0.5F, 0.5F, 1.0F)
    private val BLUE_COLOR = floatArrayOf(0.5F, 0.5F, 1.0F, 1.0F)
    private val GREEN_COLOR = floatArrayOf(0.5F, 1.0F, 0.5F, 1.0F)

    private fun renderTargetBlockBox(pose: PoseStack, bufferSource: MultiBufferSource, level: ClientLevel, blockPos: BlockPos, camera: Camera, color: FloatArray = RED_COLOR, lineTo: Vec3? = null) {
        val blockState = level.getBlockState(blockPos)
        val shape = blockState.getShape(level, blockPos)
        if (shape.isEmpty) return
        RenderSystem.enableBlend()
        RenderSystem.disableDepthTest()
        RenderSystem.lineWidth(2.0f)
        pose.pushPose()
        pose.translate(-camera.position.x, -camera.position.y, -camera.position.z)
        val box = shape.bounds().inflate(0.05)
        LevelRenderer.renderLineBox(
            pose, bufferSource.getBuffer(RenderType.lines()),
            blockPos.x.toDouble() + box.minX, blockPos.y.toDouble() + box.minY, blockPos.z.toDouble() + box.minZ,
            blockPos.x.toDouble() + min(box.maxX, 1.0), blockPos.y.toDouble() + min(box.maxY, 1.0), blockPos.z.toDouble() + min(box.maxZ, 1.0),
            color[0], color[1], color[2], color[3],
        )
        if (lineTo != null) {
            val buffer = bufferSource.getBuffer(RenderType.lines())
            val centerPoint = blockPos.toVec3().add(box.center)
            for (point in listOf(centerPoint, lineTo)) {
                val x = point.x.toFloat()
                val y = point.y.toFloat()
                val z = point.z.toFloat()
                //? if <1.21 {
                buffer.vertex(pose.last().pose(), x, y, z)
                    .color(BLUE_COLOR[0], BLUE_COLOR[1], BLUE_COLOR[2], BLUE_COLOR[3])
                    .normal(pose.last().normal(), 0.0F, 1.0F, 0.0F).endVertex()
                //? } else {
                /*buffer.addVertex(pose.last().pose(), x, y, z)
                    .setColor(BLUE_COLOR[0], BLUE_COLOR[1], BLUE_COLOR[2], BLUE_COLOR[3])
                    .setNormal(pose.last(), 0.0F, 1.0F, 0.0F)
                *///? }
            }
        }
        pose.popPose()
        RenderSystem.disableBlend()
        RenderSystem.enableDepthTest()
    }

    fun render(pose: PoseStack, bufferSource: MultiBufferSource, level: ClientLevel, camera: Camera) {
        val minecraft = Minecraft.getInstance()
        val selectedItem = minecraft.player?.inventory?.getSelected()
        if (selectedItem != null && selectedItem.`is`(ModItems.SMART_SCREWDRIVER.get())) {
            val selectedBlock = selectedItem.target() ?: return
            renderTargetBlockBox(pose, bufferSource, level, selectedBlock, camera)
            val blockEntity = level.getBlockEntity(selectedBlock)
            if (blockEntity is SwitchBlockEntity) {
                val center = blockEntity.blockPos.toVec3().add(blockEntity.blockState.getShape(level, blockEntity.blockPos).bounds().center)
                blockEntity.connectedBlocks.forEach {
                    renderTargetBlockBox(pose, bufferSource, level, it, camera, color = GREEN_COLOR, lineTo = center)
                }
            }
        }
    }
}
