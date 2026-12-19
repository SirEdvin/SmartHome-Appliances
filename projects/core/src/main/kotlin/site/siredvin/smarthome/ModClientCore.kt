package site.siredvin.smarthome

import net.minecraft.client.color.block.BlockColors
import net.minecraft.client.color.item.ItemColors
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import site.siredvin.smarthome.client.renderer.SwitchBlockEntityRenderer
import site.siredvin.smarthome.common.block.LightBlockColor
import site.siredvin.smarthome.common.item.LightItemColor
import site.siredvin.smarthome.common.setup.ModBlockEntityTypes
import site.siredvin.smarthome.common.setup.ModBlocks
import java.util.function.Consumer
import java.util.function.Supplier

object ModClientCore {
    val EXTRA_MODELS = emptyArray<String>()

    fun registerExtraModels(register: Consumer<ResourceLocation>) {
        EXTRA_MODELS.forEach { register.accept(ModCore.id(it)) }
    }

    fun lights() = arrayOf(ModBlocks.LAMP.get(), ModBlocks.LED_PANEL.get(), ModBlocks.SMOOTH_LED_PANEL.get())

    // Only Fabric uses the vanilla registration API. Forge loaders register through their events.
    @Suppress("DEPRECATION")
    fun registerBlockColors(blockColors: BlockColors) = blockColors.register(LightBlockColor, *lights())

    @Suppress("DEPRECATION")
    fun registerItemColors(itemColors: ItemColors) = itemColors.register(LightItemColor, *lights())

    @Suppress("UNCHECKED_CAST")
    val EXTRA_BLOCK_ENTITY_RENDERERS: Array<Supplier<BlockEntityType<BlockEntity>>> = arrayOf(
//        BlockEntityTypes.SWITCH as Supplier<BlockEntityType<BlockEntity>>,
    )

    @Suppress("UNCHECKED_CAST")
    fun getBlockEntityRendererProvider(type: BlockEntityType<BlockEntity>): BlockEntityRendererProvider<BlockEntity> {
        if (type == ModBlockEntityTypes.SWITCH.get()) {
            return BlockEntityRendererProvider { SwitchBlockEntityRenderer() } as BlockEntityRendererProvider<BlockEntity>
        }
        throw IllegalArgumentException("There is no extra renderer for $type")
    }

    fun onInit() {
    }
}
