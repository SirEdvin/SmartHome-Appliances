package site.siredvin.smarthome.tags

import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import site.siredvin.smarthome.ModCore

object ModBlockTags {
    val LIGHT_BLOCK = TagKey.create(Registries.BLOCK, ModCore.id("light_block"))
}
