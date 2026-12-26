package wiki.ecohub.stattrackers.api.stat

/** A stat's `tracker` section. */
data class StatTracker(
    /** `tracker.item`: the item lookup string. */
    val item: String,
    /** `tracker.name`, unformatted. */
    val name: String,
    /** `tracker.lore`, unformatted. */
    val lore: List<String>,
    /** `tracker.craftable`: the tracker has a crafting recipe. */
    val craftable: Boolean,
    /** `tracker.recipe`: the crafting recipe, used when [craftable] is true. */
    val recipe: TrackerRecipe
)
