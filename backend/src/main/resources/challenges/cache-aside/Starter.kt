class ProductLookup(
    private val ttlMs: Long,
    private val now: () -> Long,
    private val load: (String) -> String?
) {
    fun find(id: String): String? = TODO()

    fun invalidate(id: String) { TODO() }
}
