package site.siredvin.smarthome.common.item

import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import site.siredvin.broccolium.modules.base.item.DescriptiveBlockItem

class LampItem(block: Block) : DescriptiveBlockItem(block, Properties().stacksTo(64)) {

    override fun getDescriptionId(stack: ItemStack): String {
        val color = stack.lightColor() ?: DyeColor.WHITE
        return "$descriptionId.${color.getName().lowercase()}"
    }
}
