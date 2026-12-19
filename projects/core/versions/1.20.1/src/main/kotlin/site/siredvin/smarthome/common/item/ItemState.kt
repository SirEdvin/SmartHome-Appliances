package site.siredvin.smarthome.common.item

import net.minecraft.core.BlockPos
import net.minecraft.nbt.NbtUtils
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import site.siredvin.smarthome.common.item.SmartScrewdriver.Companion.TARGET_BLOCK_TAG

internal fun ItemStack.lightColor(): DyeColor? = getTagElement("BlockStateTag")?.let {
    DyeColor.byName(it.getString("color"), null)
}

internal fun ItemStack.target(): BlockPos? = tag?.takeIf { it.contains(TARGET_BLOCK_TAG, 10) }
    ?.getCompound(TARGET_BLOCK_TAG)?.let(NbtUtils::readBlockPos)

internal fun ItemStack.select(pos: BlockPos?) {
    if (pos == null) removeTagKey(TARGET_BLOCK_TAG) else addTagElement(TARGET_BLOCK_TAG, NbtUtils.writeBlockPos(pos))
}
