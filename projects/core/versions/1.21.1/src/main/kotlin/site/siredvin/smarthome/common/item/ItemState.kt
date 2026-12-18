package site.siredvin.smarthome.common.item

import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.NbtUtils
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import site.siredvin.smarthome.common.block.ColoredLightBlock
import site.siredvin.smarthome.common.item.SmartScrewdriver.Companion.TARGET_BLOCK_TAG

internal fun ItemStack.lightColor(): DyeColor? = get(DataComponents.BLOCK_STATE)?.get(ColoredLightBlock.COLOR)

internal fun ItemStack.target(): BlockPos? = get(DataComponents.CUSTOM_DATA)?.let {
    NbtUtils.readBlockPos(it.copyTag(), TARGET_BLOCK_TAG).orElse(null)
}

internal fun ItemStack.select(pos: BlockPos?) {
    CustomData.update(DataComponents.CUSTOM_DATA, this) {
        if (pos == null) it.remove(TARGET_BLOCK_TAG) else it.put(TARGET_BLOCK_TAG, NbtUtils.writeBlockPos(pos))
    }
}
