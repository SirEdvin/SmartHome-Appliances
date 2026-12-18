package site.siredvin.smarthome

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.RenderType
//? if <1.21 {
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterColorHandlersEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
//? } else {
/*import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
*///? }
import site.siredvin.smarthome.client.render.SmartScrewdriverRenderingLayer
import site.siredvin.smarthome.common.block.LightBlockColor
import site.siredvin.smarthome.common.item.LightItemColor

//? if <1.21 {
@EventBusSubscriber(modid = ModCore.MOD_ID, value = [Dist.CLIENT], bus = EventBusSubscriber.Bus.MOD)
object ForgeModClient {
//? } else {
/*@EventBusSubscriber(modid = ModCore.MOD_ID, value = [Dist.CLIENT])
object ForgeModClient {
*///? }
    @SubscribeEvent
    fun blockColors(event: RegisterColorHandlersEvent.Block) = event.register(LightBlockColor, *ModClientCore.lights())

    @SubscribeEvent
    fun itemColors(event: RegisterColorHandlersEvent.Item) = event.register(LightItemColor, *ModClientCore.lights())
}

@EventBusSubscriber(modid = ModCore.MOD_ID, value = [Dist.CLIENT])
object ForgeOverlay {
    @SubscribeEvent
    fun render(event: RenderLevelStageEvent) {
        if (event.stage != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return
        val client = Minecraft.getInstance()
        val level = client.level ?: return
        val buffers = client.renderBuffers().bufferSource()
        SmartScrewdriverRenderingLayer.render(event.poseStack, buffers, level, event.camera)
        buffers.endBatch(RenderType.lines())
    }
}
