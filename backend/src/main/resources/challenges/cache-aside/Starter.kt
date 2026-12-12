class ProductLookup(
    private val cache: MutableMap<String, String>,
    private val load: (String) -> String?
) {
    fun find(id: String): String? = TODO()
}
