package wiki.ecohub.stattrackers.api.stat

/** A tracker's recipe, registered only when `tracker.craftable` is true and it has ingredients. */
data class TrackerRecipe(
    /** `tracker.recipe`: the ingredient lookup strings. */
    val ingredients: List<String>,
    /** `tracker.recipe-permission`: the permission needed to craft it, or null for none. */
    val permission: String?,
    /** `tracker.shapeless`. */
    val shapeless: Boolean
)
