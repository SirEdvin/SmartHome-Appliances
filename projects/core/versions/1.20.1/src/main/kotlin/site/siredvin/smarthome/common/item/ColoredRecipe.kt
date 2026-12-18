package site.siredvin.smarthome.common.item

import com.google.gson.JsonObject
import com.google.gson.JsonSyntaxException
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.GsonHelper
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.ShapelessRecipe

// Vanilla 1.20 JSON drops result NBT, but its network codec preserves the complete stack.
object ColoredRecipe : RecipeSerializer<ShapelessRecipe> by RecipeSerializer.SHAPELESS_RECIPE {
    override fun fromJson(id: ResourceLocation, json: JsonObject): ShapelessRecipe {
        val recipe = RecipeSerializer.SHAPELESS_RECIPE.fromJson(id, json)
        val color = DyeColor.byName(GsonHelper.getAsString(json, "color"), null) ?: throw JsonSyntaxException("Invalid light color")
        if (color != DyeColor.WHITE) {
            recipe.getResultItem(RegistryAccess.EMPTY).getOrCreateTagElement("BlockStateTag").putString("color", color.serializedName)
        }
        return recipe
    }
}
