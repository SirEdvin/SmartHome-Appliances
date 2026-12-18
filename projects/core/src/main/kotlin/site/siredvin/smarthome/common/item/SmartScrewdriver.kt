package site.siredvin.smarthome.common.item

import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import site.siredvin.broccolium.modules.base.item.DescriptiveItem
import site.siredvin.smarthome.common.blockentity.SwitchBlockEntity
import site.siredvin.smarthome.data.ModText
import site.siredvin.smarthome.tags.ModBlockTags

class SmartScrewdriver : DescriptiveItem(Properties().stacksTo(1)) {

    companion object {
        val TARGET_BLOCK_TAG = "targetBlock"
    }

    override fun use(level: Level, player: Player, interactionHand: InteractionHand): InteractionResultHolder<ItemStack> {
        val itemInHand = player.getItemInHand(interactionHand)
        if (interactionHand == InteractionHand.OFF_HAND) {
            return InteractionResultHolder.pass(itemInHand)
        }
        itemInHand.select(null)
        return InteractionResultHolder.pass(itemInHand)
    }

    override fun useOn(context: UseOnContext): InteractionResult {
        if (context.player?.pose != Pose.CROUCHING) {
            return InteractionResult.PASS
        }
        val blockState = context.level.getBlockState(context.clickedPos)
        val itemInHand = context.itemInHand
        if (blockState.isAir) {
            if (itemInHand.target() == null) return InteractionResult.PASS
            itemInHand.select(null)
            return InteractionResult.SUCCESS
        }
        if (context.level.getBlockEntity(context.clickedPos) is SwitchBlockEntity) {
            itemInHand.select(context.clickedPos)
            return InteractionResult.SUCCESS
        }
        val target = itemInHand.target()
        if (target != null && blockState.`is`(ModBlockTags.LIGHT_BLOCK) && context.level.chunkSource.hasChunk(target.x shr 4, target.z shr 4)) {
            val attachedBlockEntity = context.level.getBlockEntity(target) as? SwitchBlockEntity ?: return InteractionResult.PASS
            if (context.level.isClientSide) return InteractionResult.SUCCESS
            val result = attachedBlockEntity.toggle(context.clickedPos, context.level)
            return if (result) InteractionResult.CONSUME else InteractionResult.SUCCESS
        }
        return super.useOn(context)
    }

    override fun appendHoverText(
        itemStack: ItemStack,
        //? if <1.21 {
        level: Level?,
        //? } else {
        /*context: TooltipContext,
        *///? }
        list: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        itemStack.target()?.let { list.add(ModText.SCREWDRIVER_TARGET_BLOCK.format(it)) }
        //? if <1.21 {
        super.appendHoverText(itemStack, level, list, tooltipFlag)
        //? } else {
        /*super.appendHoverText(itemStack, context, list, tooltipFlag)
        *///? }
    }
}
