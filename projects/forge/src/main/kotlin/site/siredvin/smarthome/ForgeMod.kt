package site.siredvin.smarthome

import net.minecraft.core.registries.Registries
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
//? if <1.21 {
import net.minecraftforge.common.crafting.StrictNBTIngredient
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.registries.DeferredRegister
import thedarkcolour.kotlinforforge.forge.MOD_CONTEXT
//? } else {
/*import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.crafting.DataComponentIngredient
import net.neoforged.neoforge.registries.DeferredRegister
*///? }
import site.siredvin.broccolium.ForgeBroccolium
import site.siredvin.broccolium.modules.platform.ForgeInnerBasePlatform
import site.siredvin.smarthome.xplat.ModCommonHooks
import site.siredvin.smarthome.xplat.ModRecipeIngredients

//? if <1.21 {
@Mod(ModCore.MOD_ID)
object ForgeMod : ForgeInnerBasePlatform(), ModRecipeIngredients {
    private val bus = MOD_CONTEXT.getKEventBus()
    override val recipeSerializers = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ModCore.MOD_ID)
    override fun itemStackIngredient(itemStack: ItemStack): Ingredient = StrictNBTIngredient.of(itemStack)

//? } else {
/*@Mod(ModCore.MOD_ID)
class ForgeMod(bus: IEventBus) : ForgeInnerBasePlatform(), ModRecipeIngredients {
    override fun itemStackIngredient(itemStack: ItemStack): Ingredient {
        val state = net.minecraft.core.component.DataComponents.BLOCK_STATE
        return DataComponentIngredient.of(false, state, checkNotNull(itemStack.get(state)), itemStack.item)
    }
*///? }
    override val modID = ModCore.MOD_ID
    override val blocksRegistry = DeferredRegister.create(Registries.BLOCK, modID)
    override val itemsRegistry = DeferredRegister.create(Registries.ITEM, modID)
    override val blockEntityTypesRegistry = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, modID)
    override val creativeTabRegistry = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, modID)

    init {
        ForgeBroccolium.sayHi()
        ModCore.configure(this, this)
        ModCommonHooks.onRegister()
        blocksRegistry.register(bus)
        itemsRegistry.register(bus)
        blockEntityTypesRegistry.register(bus)
        creativeTabRegistry.register(bus)
        //? if <1.21
        recipeSerializers.register(bus)
    }
}
