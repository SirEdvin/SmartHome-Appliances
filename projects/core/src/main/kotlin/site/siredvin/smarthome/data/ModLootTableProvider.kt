package site.siredvin.smarthome.data

import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.loot.LootTableSubProvider
//? if <1.21 {
import net.minecraft.resources.ResourceLocation
//? } else {
/*import net.minecraft.resources.ResourceKey
*///? }
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import site.siredvin.broccolium.modules.data.loot.LootTableHelper
import site.siredvin.smarthome.common.setup.ModBlocks
import site.siredvin.smarthome.xplat.ModPlatform
import java.util.function.BiConsumer

object ModLootTableProvider {
    fun getTables(): List<LootTableProvider.SubProviderEntry> = listOf(
        LootTableProvider.SubProviderEntry({
            LootTableSubProvider {
                registerBlocks(it)
            }
        }, LootContextParamSets.BLOCK),
    )

    //? if <1.21 {
    fun registerBlocks(@Suppress("UNUSED_PARAMETER") consumer: BiConsumer<ResourceLocation, LootTable.Builder>) {
        //? } else {
        /*fun registerBlocks(@Suppress("UNUSED_PARAMETER") consumer: BiConsumer<ResourceKey<LootTable>, LootTable.Builder>) {
        *///? }
        val lootTable = LootTableHelper(ModPlatform.holder)
        lootTable.computedDrop(ModBlocks.LAMP)
        lootTable.computedDrop(ModBlocks.SWITCH)
        lootTable.computedDrop(ModBlocks.LED_PANEL)
        lootTable.computedDrop(ModBlocks.SMOOTH_LED_PANEL)
        lootTable.validate()
    }
}
