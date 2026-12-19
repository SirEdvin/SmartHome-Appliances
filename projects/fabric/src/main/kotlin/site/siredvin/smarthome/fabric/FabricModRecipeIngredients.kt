package site.siredvin.smarthome.fabric

import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import site.siredvin.smarthome.xplat.ModRecipeIngredients

object FabricModRecipeIngredients : ModRecipeIngredients {
    override fun itemStackIngredient(itemStack: ItemStack): Ingredient {
        //? if <1.21 {
        return DefaultCustomIngredients.nbt(itemStack, true)
        //? } else {
        /*return DefaultCustomIngredients.components(itemStack)
        *///? }
    }
}
