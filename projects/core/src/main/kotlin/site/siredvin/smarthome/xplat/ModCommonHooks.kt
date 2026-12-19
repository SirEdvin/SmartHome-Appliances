package site.siredvin.smarthome.xplat

import site.siredvin.broccolium.modules.platform.PlatformToolkit
import site.siredvin.smarthome.ModCore
import site.siredvin.smarthome.common.setup.ModBlockEntityTypes
import site.siredvin.smarthome.common.setup.ModBlocks
import site.siredvin.smarthome.common.setup.ModItems

object ModCommonHooks {

    fun onRegister() {
        //? if <1.21
        ModPlatform.registerRecipeSerializer(ModCore.id("colored"), site.siredvin.smarthome.common.item.ColoredRecipe)
        ModItems.doSomething()
        ModBlocks.doSomething()
        ModBlockEntityTypes.doSomething()
        ModPlatform.registerCreativeTab(
            ModCore.id("tab"),
            ModCore.configureCreativeTab(PlatformToolkit.get().createTabBuilder()).build(),
        )
    }
}
