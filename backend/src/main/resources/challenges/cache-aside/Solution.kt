class ProductLookup(
    private val cache: MutableMap<String, String>,
    private val load: (String) -> String?
) {
    fun find(id: String): String? {
        cache[id]?.let { return it }
        val product = load(id) ?: return null
        cache[id] = product
        return product
    }
}
