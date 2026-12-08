package org.agent.hexstruction.config

import net.neoforged.neoforge.common.ModConfigSpec

object HexstructionConfig {
    private val BUILDER = ModConfigSpec.Builder()

    private val STRUCTURE_CONSUME_WHITELIST: ModConfigSpec.ConfigValue<List<String>> = BUILDER
        .comment("Blocks in the hexstruction:structure_save_banned tag that Devour Structure may take anyway (block ids)")
        .translation("hexstruction.config.structureConsumeWhitelist")
        .defineListAllowEmpty("structureConsumeWhitelist", listOf<String>(), { "" }) { it is String }

    @JvmField
    val SPEC: ModConfigSpec = BUILDER.build()

    /** Same shape as upstream's `HexstructionConfig.server.structureConsumeWhitelist`. */
    object server {
        @JvmStatic
        val structureConsumeWhitelist: List<String>
            get() = if (SPEC.isLoaded) STRUCTURE_CONSUME_WHITELIST.get() else listOf()
    }
}
