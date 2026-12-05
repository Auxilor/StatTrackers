package com.willfp.stattrackers.stats.service

import com.willfp.stattrackers.core.registry.ConfigDrivenRegistry

/** The loaded stats. */
class StatService(
    private val registry: ConfigDrivenRegistry<Stat>
) {
    fun all(): Collection<Stat> = registry.all()

    fun find(id: String?): Stat? = registry.find(id)
}
