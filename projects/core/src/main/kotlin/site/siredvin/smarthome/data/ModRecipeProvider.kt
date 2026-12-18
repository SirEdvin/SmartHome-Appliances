package site.siredvin.smarthome.data

import com.google.gson.JsonObject
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.FinishedRecipe
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.DyeItem
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.RecipeSerializer
import site.siredvin.broccolium.modules.data.recipe.TweakedShapedRecipeBuilder
import site.siredvin.broccolium.modules.data.recipe.TweakedShapelessRecipeBuilder
import site.siredvin.smarthome.ModCore
import site.siredvin.smarthome.common.item.ColoredRecipe
import site.siredvin.smarthome.common.setup.ModBlocks
import site.siredvin.smarthome.xplat.ModRecipeIngredients
import java.util.function.Consumer

class ModRecipeProvider(output: PackOutput) : RecipeProvider(output) {
    override fun buildRecipes(consumer: Consumer<FinishedRecipe>) {
        TweakedShapedRecipeBuilder.shaped(ModBlocks.LAMP.get(), 4)
            .define('P', Items.GLASS_PANE)
            .define('T', Items.TORCH)
            .define('S', Items.SMOOTH_STONE)
            .pattern(" P ")
            .pattern("PTP")
            .pattern(" S ")
            .save(consumer)
        TweakedShapedRecipeBuilder.shaped(ModBlocks.LED_PANEL.get(), 9)
            .define('P', Items.GLASS_PANE)
            .define('T', Items.TORCH)
            .define('S', Items.SMOOTH_STONE)
            .pattern("PPP")
            .pattern("TTT")
            .pattern("SSS")
            .save(consumer)
        TweakedShapelessRecipeBuilder.shapeless(ModBlocks.SWITCH.get(), 2)
            .requires(Items.STONE_BUTTON).requires(Items.SMOOTH_STONE).save(consumer)
        DyeColor.entries.forEach { color ->
            val colored = Consumer<FinishedRecipe> { recipe ->
                consumer.accept(object : FinishedRecipe by recipe {
                    override fun getType(): RecipeSerializer<*> = ColoredRecipe
                    override fun serializeRecipeData(json: JsonObject) {
                        recipe.serializeRecipeData(json)
                        json.addProperty("color", color.serializedName)
                    }
                })
            }
            for (block in listOf(ModBlocks.LAMP.get(), ModBlocks.LED_PANEL.get())) {
                val name = if (block === ModBlocks.LAMP.get()) "lamp" else "led_panel"
                for (count in listOf(1, 8)) {
                    val suffix = if (count == 1) "" else "_8"
                    TweakedShapelessRecipeBuilder.shapeless(block, count)
                        .requires(block, count).requires(DyeItem.byColor(color))
                        .save(colored, ModCore.id("${name}_${color.serializedName}$suffix"))
                }
            }
            val panel = ModBlocks.LED_PANEL.get()
            val smooth = ModBlocks.SMOOTH_LED_PANEL.get()
            TweakedShapelessRecipeBuilder.shapeless(smooth)
                .requires(ModRecipeIngredients.get().itemStackIngredient(panel.createColoredItemStack(color)))
                .save(colored, ModCore.id("smooth_led_panel_${color.serializedName}"))
            TweakedShapelessRecipeBuilder.shapeless(panel)
                .requires(ModRecipeIngredients.get().itemStackIngredient(smooth.createColoredItemStack(color)))
                .save(colored, ModCore.id("led_panel_${color.serializedName}_back"))
        }
    }
}
