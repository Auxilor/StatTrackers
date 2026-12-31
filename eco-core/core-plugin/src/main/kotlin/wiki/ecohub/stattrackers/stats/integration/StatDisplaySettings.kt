package wiki.ecohub.stattrackers.stats.integration

import wiki.ecohub.core.plugin.EcoPlugin

/** The config.yml values that change how tracked items look. */
class StatDisplaySettings(private val plugin: EcoPlugin) {
    /** `display-at-top`: show tracked stats at the top of the lore rather than at the bottom. */
    val displayAtTop: Boolean
        get() = plugin.configYml.getBool("display-at-top")
}
